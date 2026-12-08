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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.openchrom.xxd.identifier.supplier.orthonym.perception.MolGraph;

/**
 * The ring assembly 1,1'-biphenyl (P-28). Ring A is numbered 1-6, ring B 1'-6',
 * the junction atoms are 1 and 1'.
 */
public final class BiphenylParent extends Parent {

	private final int[] ringA;
	private final int[] ringB;

	/**
	 * @param ringA
	 *            atoms of the first benzene ring in cyclic order starting at the junction atom
	 * @param ringB
	 *            atoms of the second benzene ring in cyclic order starting at the junction atom
	 */
	public BiphenylParent(MolGraph graph, int[] ringA, int[] ringB) {

		super(graph, concat(ringA, ringB));
		this.ringA = ringA;
		this.ringB = ringB;
	}

	private static int[] concat(int[] a, int[] b) {

		int[] atoms = new int[a.length + b.length];
		System.arraycopy(a, 0, atoms, 0, a.length);
		System.arraycopy(b, 0, atoms, a.length, b.length);
		return atoms;
	}

	@Override
	public boolean isRing() {

		return true;
	}

	@Override
	public int ringCount() {

		return 2;
	}

	@Override
	public boolean isHomogeneous() {

		return false;
	}

	@Override
	public List<Variant> variants(Set<Integer> exocyclicDouble, Set<Integer> suffixKetones) {

		List<Variant> variants = new ArrayList<>();
		for(int first = 0; first < 2; first++) {
			int[] unprimed = first == 0 ? ringA : ringB;
			int[] primed = first == 0 ? ringB : ringA;
			for(int d1 = -1; d1 <= 1; d1 += 2) {
				for(int d2 = -1; d2 <= 1; d2 += 2) {
					Map<Integer, Locant> map = new HashMap<>();
					for(int i = 0; i < 6; i++) {
						map.put(unprimed[Math.floorMod(d1 * i, 6)], Locant.of(i + 1));
						map.put(primed[Math.floorMod(d2 * i, 6)], Locant.primed(i + 1, 1));
					}
					variants.add(new Variant(map));
				}
			}
		}
		return variants;
	}

	@Override
	public String core(Variant variant, boolean omitLocants) {

		return "1,1'-biphenyl";
	}
}