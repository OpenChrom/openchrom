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
package net.openchrom.xxd.identifier.supplier.orthonym.perception;

import java.util.BitSet;

/**
 * A set of ring atoms connected by ring bonds.
 */
public final class RingSystem {

	private final int[] atoms;
	private final BitSet atomSet = new BitSet();
	private final int bondCount;

	public RingSystem(int[] atoms, int bondCount) {

		this.atoms = atoms;
		this.bondCount = bondCount;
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

	public BitSet getAtomSet() {

		return atomSet;
	}

	public int size() {

		return atoms.length;
	}

	/**
	 * Number of rings (cyclomatic number).
	 */
	public int getRingCount() {

		return bondCount - atoms.length + 1;
	}

	/**
	 * Number of ring bonds of the given atom inside this ring system.
	 */
	public int ringDegree(MolGraph graph, int atom) {

		int degree = 0;
		for(int n : graph.neighbors(atom)) {
			if(atomSet.get(n) && graph.isRingBond(atom, n)) {
				degree++;
			}
		}
		return degree;
	}
}