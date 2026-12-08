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
package net.openchrom.xxd.identifier.supplier.orthonym.assembly;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.openscience.cdk.interfaces.IAtomContainer;
import org.openscience.cdk.interfaces.IBond;
import org.openscience.cdk.interfaces.IDoubleBondStereochemistry;
import org.openscience.cdk.interfaces.IStereoElement;
import org.openscience.cdk.interfaces.ITetrahedralChirality;
import org.openscience.cdk.stereo.Stereocenters;

import net.openchrom.xxd.identifier.supplier.orthonym.perception.MolGraph;

/**
 * The stereo elements of the input structure (tetrahedral centres and double bonds).
 * Their descriptors (R/S, E/Z) are not computed by a CIP labeller: each element gets a
 * placeholder in the name and the descriptors are resolved against the InChI of the
 * input during verification.
 */
public final class Stereo {

	public static final char MARK = '§';
	//
	private final int[] tetrahedral;
	private final Map<Long, Integer> doubleBonds = new HashMap<>();
	private final List<Boolean> isTetrahedral = new ArrayList<>();

	private Stereo(int size) {

		tetrahedral = new int[size];
		Arrays.fill(tetrahedral, -1);
	}

	public static Stereo none(int size) {

		return new Stereo(size);
	}

	public static Stereo of(MolGraph graph) {

		IAtomContainer container = graph.getContainer();
		Stereo stereo = new Stereo(graph.size());
		Stereocenters centres = Stereocenters.of(container);
		for(IStereoElement<?, ?> element : container.stereoElements()) {
			if(element instanceof ITetrahedralChirality chirality) {
				int focus = chirality.getFocus().getIndex();
				if(centres.isStereocenter(focus)) {
					stereo.tetrahedral[focus] = stereo.isTetrahedral.size();
					stereo.isTetrahedral.add(true);
				}
			} else if(element instanceof IDoubleBondStereochemistry doubleBond) {
				IBond bond = doubleBond.getStereoBond();
				int a = bond.getBegin().getIndex();
				int b = bond.getEnd().getIndex();
				if(centres.isStereocenter(a) && centres.isStereocenter(b) && !smallRing(graph, bond)) {
					stereo.doubleBonds.put(MolGraph.key(a, b), stereo.isTetrahedral.size());
					stereo.isTetrahedral.add(false);
				}
			}
		}
		return stereo;
	}

	private static boolean smallRing(MolGraph graph, IBond bond) {

		return bond.isInRing() && ringSize(graph.getContainer(), bond) < 8;
	}

	private static int ringSize(IAtomContainer mol, IBond bond) {

		org.openscience.cdk.graph.Cycles cycles = org.openscience.cdk.graph.Cycles.mcb(mol);
		int min = Integer.MAX_VALUE;
		for(org.openscience.cdk.interfaces.IAtomContainer ring : cycles.toRingSet().atomContainers()) {
			if(ring.contains(bond)) {
				min = Math.min(min, ring.getAtomCount());
			}
		}
		return min;
	}

	public int size() {

		return isTetrahedral.size();
	}

	public boolean isEmpty() {

		return isTetrahedral.isEmpty();
	}

	public boolean isTetrahedral(int index) {

		return isTetrahedral.get(index);
	}

	public int tetrahedral(int atom) {

		return tetrahedral[atom];
	}

	public int doubleBond(int a, int b) {

		Integer index = doubleBonds.get(MolGraph.key(a, b));
		return index == null ? -1 : index;
	}

	public static String mark(int index) {

		return MARK + Integer.toString(index) + MARK;
	}
}