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
package net.openchrom.xxd.identifier.supplier.orthonym.model;

import java.util.List;

import org.openscience.cdk.exception.CDKException;
import org.openscience.cdk.interfaces.IAtomContainer;
import org.openscience.cdk.silent.SilentChemObjectBuilder;
import org.openscience.cdk.smiles.SmilesParser;
import org.openscience.cdk.tools.manipulator.AtomContainerManipulator;

import net.openchrom.xxd.identifier.supplier.orthonym.assembly.Namer;
import net.openchrom.xxd.identifier.supplier.orthonym.assembly.Stereo;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.MolGraph;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.NamingException;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.Structure;
import net.openchrom.xxd.identifier.supplier.orthonym.validation.RoundTrip;
import net.openchrom.xxd.identifier.supplier.orthonym.validation.StereoResolver;

/**
 * Orthonym: verified IUPAC names for chemical structures.
 * <p>
 * Java implementation of the algorithm of Rajan, Zielesny and Steinbeck (ChemRxiv 2026,
 * doi:10.26434/chemrxiv.15009769/v1) using CDK and OPSIN. A structure is perceived, the
 * rules of the IUPAC 2013 recommendations are applied and a name is assembled. Before a
 * name is emitted, three checks must pass:
 * <ol>
 * <li>every heavy atom is accounted for by exactly one part of the name,</li>
 * <li>OPSIN reads the name back to a structure,</li>
 * <li>the standard InChI(Key) of that structure equals that of the input.</li>
 * </ol>
 * If no candidate passes, the engine declines with a reason. It never guesses.
 * </p>
 */
public final class Orthonym {

	private final SmilesParser smilesParser = new SmilesParser(SilentChemObjectBuilder.getInstance());
	private final RoundTrip roundTrip = new RoundTrip();
	private final StereoResolver stereoResolver = new StereoResolver(roundTrip);

	/**
	 * Names the structure given as SMILES.
	 */
	public OrthonymResult getName(String smiles) {

		if(smiles == null || smiles.isBlank()) {
			return OrthonymResult.abstain(smiles, "No structure.", null);
		}

		IAtomContainer container;
		try {
			container = smilesParser.parseSmiles(smiles.trim());
		} catch(CDKException e) {
			return OrthonymResult.abstain(smiles, "SMILES could not be parsed: " + e.getMessage(), null);
		}
		return getName(smiles, container);
	}

	/**
	 * Names the structure given as CDK atom container (the container is not modified).
	 */
	public OrthonymResult getName(IAtomContainer molecule) {

		try {
			return getName(null, molecule.clone());
		} catch(CloneNotSupportedException e) {
			return OrthonymResult.abstain(null, "Structure could not be copied.", null);
		}
	}

	private OrthonymResult getName(String smiles, IAtomContainer container) {

		AtomContainerManipulator.suppressHydrogens(container);
		String targetInchi = RoundTrip.inchi(container);
		String inchiKey = RoundTrip.inchiKey(container);
		if(targetInchi == null) {
			return OrthonymResult.abstain(smiles, "No InChI could be computed for the input.", null);
		}
		try {
			MolGraph graph = new MolGraph(container);
			Structure structure = Structure.perceive(graph);
			Stereo stereo = hasStereoLayers(targetInchi) ? Stereo.of(graph) : Stereo.none(graph.size());
			Namer namer = new Namer(structure, stereo);
			List<String> candidates = namer.name();
			for(String candidate : candidates) {
				String verified = stereoResolver.resolve(candidate, stereo, targetInchi);
				if(verified != null) {
					return OrthonymResult.verified(smiles, verified, inchiKey);
				}
			}
			return OrthonymResult.abstain(smiles, "No candidate name was read back to the input structure.", inchiKey);
		} catch(NamingException e) {
			return OrthonymResult.abstain(smiles, e.getMessage(), inchiKey);
		} catch(RuntimeException e) {
			return OrthonymResult.abstain(smiles, "Internal error: " + e, inchiKey);
		}
	}

	private static boolean hasStereoLayers(String inchi) {

		for(String part : inchi.split("/")) {
			if(part.startsWith("t") || part.startsWith("b")) {
				return true;
			}
		}
		return false;
	}
}