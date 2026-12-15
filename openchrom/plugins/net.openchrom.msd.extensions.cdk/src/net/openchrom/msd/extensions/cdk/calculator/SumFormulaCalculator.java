/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Matthias Mailänder - initial API and implementation
 *******************************************************************************/
package net.openchrom.msd.extensions.cdk.calculator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import org.openscience.cdk.DefaultChemObjectBuilder;
import org.openscience.cdk.config.IsotopeFactory;
import org.openscience.cdk.config.Isotopes;
import org.openscience.cdk.exception.CDKException;
import org.openscience.cdk.formula.MolecularFormulaGenerator;
import org.openscience.cdk.formula.MolecularFormulaRange;
import org.openscience.cdk.formula.rules.IRule;
import org.openscience.cdk.formula.rules.NitrogenRule;
import org.openscience.cdk.formula.rules.RDBERule;
import org.openscience.cdk.interfaces.IChemObjectBuilder;
import org.openscience.cdk.interfaces.IIsotope;
import org.openscience.cdk.interfaces.IMolecularFormula;
import org.openscience.cdk.tools.manipulator.MolecularFormulaManipulator;

import net.openchrom.msd.extensions.cdk.preferences.PreferenceSupplier;

/**
 * Suggests sum formulas whose mass matches a given mass within a tolerance,
 * built only from the selected elements.
 */
public class SumFormulaCalculator {

	public enum MassType {

		/**
		 * Exact mass of the most abundant isotope of each element, as measured by MS.
		 */
		MONOISOTOPIC("Monoisotopic"),
		/**
		 * Natural abundance weighted mass of each element (molecular weight).
		 */
		AVERAGE("Average");

		private final String label;

		private MassType(String label) {

			this.label = label;
		}

		public String getLabel() {

			return label;
		}
	}

	public record SumFormula(String formula, double mass, double error) {
	}

	public static final int DEFAULT_MAX_RESULTS = 1000;

	/**
	 * Returns the sum formulas with |mass - target| <= delta, sorted by the absolute error.
	 * The CDK MolecularFormulaGenerator uses the round robin algorithm and falls back to full
	 * enumeration for ill-posed problems, e.g. a mass window of 1 Da or more.
	 * Formulas that fail the ring plus double bond equivalents (RDBE) rule, e.g. radicals or
	 * negative unsaturation, or the nitrogen rule are dropped if the rule is enabled.
	 * At most maxResults formulas are returned.
	 */
	public List<SumFormula> calculate(double mass, double delta, Collection<String> elements, MassType massType, int maxResults) throws IOException, CDKException {

		List<SumFormula> results = new ArrayList<>();
		if(mass <= 0 || delta < 0 || elements == null || elements.isEmpty() || maxResults <= 0) {
			return results;
		}

		double minMass = Math.max(0, mass - delta);
		double maxMass = mass + delta;

		IsotopeFactory isotopeFactory = Isotopes.getInstance();
		IChemObjectBuilder builder = DefaultChemObjectBuilder.getInstance();
		MolecularFormulaRange range = new MolecularFormulaRange();
		for(String symbol : elements) {
			IIsotope isotope = createIsotope(isotopeFactory, builder, symbol, massType);
			int maxCount = (int)Math.floor(maxMass / isotope.getExactMass());
			if(maxCount > 0) {
				range.addIsotope(isotope, 0, maxCount);
			}
		}

		if(range.getIsotopeCount() == 0) {
			return results;
		}

		List<IRule> rules = new ArrayList<>();

		if(PreferenceSupplier.isRDBERule()) {
			rules.add(new RDBERule());
		}
		if(PreferenceSupplier.isNitrogenRule()) {
			rules.add(new NitrogenRule());
		}

		MolecularFormulaGenerator generator = new MolecularFormulaGenerator(builder, minMass, maxMass, range);
		IMolecularFormula molecularFormula;
		while(results.size() < maxResults && (molecularFormula = generator.getNextFormula()) != null) {
			if(!isValid(molecularFormula, rules)) {
				continue;
			}
			double formulaMass = getMass(molecularFormula);
			String formula = MolecularFormulaManipulator.getString(molecularFormula);
			results.add(new SumFormula(formula, formulaMass, formulaMass - mass));
		}

		results.sort(Comparator.comparingDouble((SumFormula sumFormula) -> Math.abs(sumFormula.error())).thenComparing(SumFormula::formula));
		return results;
	}

	private static boolean isValid(IMolecularFormula molecularFormula, List<IRule> rules) throws CDKException {

		for(IRule rule : rules) {
			if(rule.validate(molecularFormula) < 1.0) {
				return false;
			}
		}
		return true;
	}

	private static IIsotope createIsotope(IsotopeFactory isotopeFactory, IChemObjectBuilder builder, String symbol, MassType massType) {

		IIsotope majorIsotope = isotopeFactory.getMajorIsotope(symbol);
		if(majorIsotope == null) {
			throw new IllegalArgumentException("Unknown element: " + symbol);
		}

		if(massType == MassType.AVERAGE) {
			/*
			 * The generators only use the exact mass of the isotope, so an isotope
			 * with the natural mass represents the element. The nominal mass number
			 * of the major isotope is kept for the nitrogen rule.
			 */
			IIsotope isotope = builder.newInstance(IIsotope.class, symbol);
			isotope.setAtomicNumber(majorIsotope.getAtomicNumber());
			isotope.setMassNumber(majorIsotope.getMassNumber());
			isotope.setExactMass(isotopeFactory.getNaturalMass(majorIsotope.getAtomicNumber()));
			return isotope;
		}

		return majorIsotope;
	}

	private static double getMass(IMolecularFormula molecularFormula) {

		double mass = 0;
		for(IIsotope isotope : molecularFormula.isotopes()) {
			mass += isotope.getExactMass() * molecularFormula.getIsotopeCount(isotope);
		}
		return mass;
	}
}
