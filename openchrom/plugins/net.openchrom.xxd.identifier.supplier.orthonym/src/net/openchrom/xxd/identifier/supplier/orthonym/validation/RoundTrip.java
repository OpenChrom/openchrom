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
package net.openchrom.xxd.identifier.supplier.orthonym.validation;

import org.openscience.cdk.exception.CDKException;
import org.openscience.cdk.inchi.InChIGenerator;
import org.openscience.cdk.inchi.InChIGeneratorFactory;
import org.openscience.cdk.interfaces.IAtomContainer;
import org.openscience.cdk.silent.SilentChemObjectBuilder;
import org.openscience.cdk.smiles.SmilesParser;

import io.github.dan2097.jnainchi.InchiStatus;
import uk.ac.cam.ch.wwmm.opsin.NameToStructure;
import uk.ac.cam.ch.wwmm.opsin.NameToStructureConfig;
import uk.ac.cam.ch.wwmm.opsin.OpsinResult;
import uk.ac.cam.ch.wwmm.opsin.OpsinResult.OPSIN_RESULT_STATUS;

/**
 * Checks 2 and 3 of Orthonym: OPSIN must read the name back to a structure and the
 * standard InChI(Key) of that structure must equal that of the input.
 */
public final class RoundTrip {

	private static NameToStructure nameToStructure;
	private final NameToStructureConfig config;
	private final SmilesParser smilesParser;

	public RoundTrip() {

		config = NameToStructureConfig.getDefaultConfigInstance();
		config.setAllowRadicals(false);
		config.setDetailedFailureAnalysis(false);
		smilesParser = new SmilesParser(SilentChemObjectBuilder.getInstance());
	}

	private static synchronized NameToStructure getNameToStructure() {

		if(nameToStructure == null) {
			nameToStructure = NameToStructure.getInstance();
		}
		return nameToStructure;
	}

	/**
	 * Returns the standard InChI of the structure or null.
	 */
	public static String inchi(IAtomContainer container) {

		try {
			InChIGenerator generator = InChIGeneratorFactory.getInChIGenerator(container);
			if(generator.getStatus() == InchiStatus.ERROR) {
				return null;
			}
			return generator.getInchi();
		} catch(CDKException e) {
			return null;
		}
	}

	/**
	 * Returns the standard InChIKey of the structure or null.
	 */
	public static String inchiKey(IAtomContainer container) {

		try {
			InChIGenerator generator = InChIGeneratorFactory.getInChIGenerator(container);
			if(generator.getStatus() == InchiStatus.ERROR) {
				return null;
			}
			return generator.getInchiKey();
		} catch(CDKException e) {
			return null;
		}
	}

	/**
	 * Parses the name with OPSIN and returns the standard InChI of the result or null.
	 */
	public String readBack(String name) {

		OpsinResult result = getNameToStructure().parseChemicalName(name, config);
		if(result.getStatus() != OPSIN_RESULT_STATUS.SUCCESS) {
			return null;
		}
		String smiles = result.getSmiles();
		if(smiles == null) {
			return null;
		}
		try {
			IAtomContainer container = smilesParser.parseSmiles(smiles);
			return inchi(container);
		} catch(CDKException e) {
			return null;
		}
	}
}