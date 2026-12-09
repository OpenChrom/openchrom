/*******************************************************************************
 * Copyright (c) 2026 Kohulan Rajan, Steinbeck Lab at Friedrich Schiller University Jena, and Beilstein-Institut zur Förderung der Chemischen Wissenschaften.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 *
 * SPDX-License-Identifier: MIT
 * 
 * Contributors:
 * Kohulan Rajan - initial API and implementation
 * Christoph Steinbeck - initial API and implementation
 * Philip Wenig - port of Python code to Java
 *******************************************************************************/
package net.openchrom.xxd.identifier.supplier.orthonym.rules;

import java.util.BitSet;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

import net.openchrom.xxd.identifier.supplier.orthonym.perception.MolGraph;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.NamingException;

/**
 * A parent hydride: an acyclic chain or a ring system (P-2 of the IUPAC 2013 recommendations).
 */
public abstract class Parent {

	protected final MolGraph graph;
	protected final int[] atoms;
	protected final BitSet atomSet = new BitSet();

	protected Parent(MolGraph graph, int[] atoms) {

		this.graph = graph;
		this.atoms = atoms;
		for(int atom : atoms) {
			atomSet.set(atom);
		}
	}

	public int[] getAtoms() {

		return atoms;
	}

	public boolean contains(int atom) {

		return atomSet.get(atom);
	}

	public int size() {

		return atoms.length;
	}

	public abstract boolean isRing();

	/**
	 * All admissible numberings (and hydro/indicated hydrogen variants) of the parent.
	 *
	 * @param exocyclicDouble
	 *            parent atoms that carry an exocyclic double bond (e.g. =O)
	 * @param suffixKetones
	 *            parent atoms whose exocyclic =O is cited as suffix '-one'
	 */
	public abstract List<Variant> variants(Set<Integer> exocyclicDouble, Set<Integer> suffixKetones) throws NamingException;

	/**
	 * Name of the parent hydride including indicated hydrogen, nondetachable heteroatom
	 * prefixes and the 'ene'/'yne' endings, e.g. 'buta-1,3-diene', '1H-indole', '2-oxabicyclo[2.2.2]octane'.
	 */
	public abstract String core(Variant variant, boolean omitLocants) throws NamingException;

	/**
	 * True if all positions are equivalent so that a single feature needs no locant.
	 */
	public abstract boolean isHomogeneous();

	public boolean isBenzene() {

		return false;
	}

	/**
	 * Saturated chain or saturated carbocycle, used for 'butyl' and 'cyclohexyl' forms.
	 */
	public boolean isSaturatedHydrocarbon() {

		return false;
	}

	public int heteroatomCount() {

		int count = 0;
		for(int atom : atoms) {
			if(!graph.isCarbon(atom)) {
				count++;
			}
		}
		return count;
	}

	public int count(String symbol) {

		int count = 0;
		for(int atom : atoms) {
			if(graph.is(atom, symbol)) {
				count++;
			}
		}
		return count;
	}

	public int ringCount() {

		return 0;
	}

	public int multipleBondCount() {

		int count = 0;
		for(int a : atoms) {
			for(int b : graph.neighbors(a)) {
				if(a < b && atomSet.get(b) && graph.order(a, b) > 1) {
					count++;
				}
			}
		}
		return count;
	}

	public int doubleBondCount() {

		int count = 0;
		for(int a : atoms) {
			for(int b : graph.neighbors(a)) {
				if(a < b && atomSet.get(b) && graph.order(a, b) == 2) {
					count++;
				}
			}
		}
		return count;
	}

	/**
	 * Hydro prefix, e.g. '1,2,3,4-tetrahydro' or an empty string.
	 */
	public String hydroPrefix(Variant variant) throws NamingException {

		if(variant.hydro.isEmpty()) {
			return "";
		}
		return join(variant.hydro) + "-" + Numerals.multiplier(variant.hydro.size()) + "hydro";
	}

	public static String join(List<Locant> locants) {

		StringJoiner joiner = new StringJoiner(",");
		for(Locant locant : locants) {
			joiner.add(locant.toString());
		}
		return joiner.toString();
	}

	/**
	 * Builds 'stem' + 'ane' or the 'ene'/'yne' endings (P-31.1.4.2).
	 */
	public static String unsaturated(String stem, List<Locant> enes, List<Locant> ynes, boolean omitLocants) throws NamingException {

		if(enes.isEmpty() && ynes.isEmpty()) {
			return stem + "ane";
		}
		StringBuilder builder = new StringBuilder(stem);
		/*
		 * Euphonic 'a' if one of the endings is multiplied (buta-1,3-diene, octadeca-17-en-10,12-diyne).
		 */
		if(enes.size() > 1 || ynes.size() > 1) {
			builder.append("a");
		}
		if(!enes.isEmpty()) {
			if(!omitLocants) {
				builder.append("-").append(join(enes)).append("-");
			}
			builder.append(Numerals.multiplier(enes.size())).append("ene");
		}
		if(!ynes.isEmpty()) {
			if(!enes.isEmpty()) {
				builder.setLength(builder.length() - 1);
			}
			if(!omitLocants) {
				builder.append("-").append(join(ynes)).append("-");
			}
			builder.append(Numerals.multiplier(ynes.size())).append("yne");
		}
		return builder.toString();
	}

	/**
	 * Locant of a bond: the lower locant, or a compound locant such as 1(6) if the locants are not consecutive.
	 */
	protected static Locant bondLocant(Locant a, Locant b, boolean consecutive) {

		Locant low = a.compareTo(b) <= 0 ? a : b;
		Locant high = low == a ? b : a;
		if(consecutive) {
			return low;
		}
		return low.withSecondary(high);
	}
}