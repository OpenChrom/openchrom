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
import net.openchrom.xxd.identifier.supplier.orthonym.perception.NamingException;

/**
 * An acyclic, unbranched carbon chain (P-21.2). The atoms are given in path order.
 */
public final class ChainParent extends Parent {

	public ChainParent(MolGraph graph, int[] path) {

		super(graph, path);
	}

	@Override
	public boolean isRing() {

		return false;
	}

	@Override
	public boolean isHomogeneous() {

		return atoms.length <= 2;
	}

	@Override
	public boolean isSaturatedHydrocarbon() {

		return multipleBondCount() == 0;
	}

	@Override
	public List<Variant> variants(Set<Integer> exocyclicDouble, Set<Integer> suffixKetones) {

		List<Variant> variants = new ArrayList<>();
		variants.add(numbering(false));
		if(atoms.length > 1) {
			variants.add(numbering(true));
		}
		return variants;
	}

	private Variant numbering(boolean reverse) {

		int n = atoms.length;
		Map<Integer, Locant> map = new HashMap<>();
		for(int i = 0; i < n; i++) {
			int atom = reverse ? atoms[n - 1 - i] : atoms[i];
			map.put(atom, Locant.of(i + 1));
		}
		Variant variant = new Variant(map);
		for(int i = 0; i + 1 < n; i++) {
			int a = atoms[i];
			int b = atoms[i + 1];
			int order = graph.order(a, b);
			Locant locant = bondLocant(map.get(a), map.get(b), true);
			if(order == 2) {
				variant.enes.add(locant);
			} else if(order == 3) {
				variant.ynes.add(locant);
			}
		}
		variant.sort();
		return variant;
	}

	@Override
	public String core(Variant variant, boolean omitLocants) throws NamingException {

		boolean omit = omitLocants || atoms.length <= 2;
		return unsaturated(Numerals.alkaneStem(atoms.length), variant.enes, variant.ynes, omit);
	}

	/**
	 * The stem, e.g. 'but' for butane.
	 */
	public String stem() throws NamingException {

		return Numerals.alkaneStem(atoms.length);
	}
}