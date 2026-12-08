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
 * Hydro prefixes, indicated hydrogen and added hydrogen for mancude ring parents
 * (P-31.1.4.2.4, P-14.7). The parent hydride has the maximum number of noncumulative
 * double bonds; positions that are saturated in the structure are expressed by
 * indicated hydrogen, 'hydro' prefixes or added hydrogen.
 */
public final class Hydro {

	private static final int MAX_EXOCYCLIC = 6;

	private Hydro() {

	}

	/**
	 * Atoms that may carry a double bond in the mancude parent hydride.
	 */
	public static List<Integer> eligible(MolGraph graph, int[] atoms, java.util.BitSet set) {

		List<Integer> eligible = new ArrayList<>();
		for(int atom : atoms) {
			int ringDegree = 0;
			for(int nb : graph.neighbors(atom)) {
				if(set.get(nb) && graph.isRingBond(atom, nb)) {
					ringDegree++;
				}
			}
			if(graph.isCarbon(atom) && ringDegree <= 3) {
				eligible.add(atom);
			} else if(graph.is(atom, "N") && ringDegree == 2) {
				eligible.add(atom);
			}
		}
		return eligible;
	}

	/**
	 * Expands a numbering into all hydro/indicated hydrogen variants.
	 */
	public static List<Variant> variants(MolGraph graph, int[] atoms, java.util.BitSet set, Variant base, Set<Integer> exocyclicDouble, Set<Integer> suffixKetones) {

		List<Integer> eligible = eligible(graph, atoms, set);
		int matching = maxMatching(graph, eligible, set, new java.util.BitSet());
		int needed = eligible.size() - 2 * matching;
		List<Integer> saturated = new ArrayList<>();
		for(int atom : eligible) {
			boolean ringDouble = false;
			for(int nb : graph.neighbors(atom)) {
				if(set.get(nb) && graph.isRingBond(atom, nb) && graph.order(atom, nb) == 2) {
					ringDouble = true;
				}
			}
			if(!ringDouble) {
				saturated.add(atom);
			}
		}
		List<Integer> exocyclic = new ArrayList<>();
		for(int atom : saturated) {
			if(exocyclicDouble.contains(atom)) {
				exocyclic.add(atom);
			}
		}
		List<Variant> variants = new ArrayList<>();
		if(exocyclic.size() > MAX_EXOCYCLIC) {
			return variants;
		}
		int subsets = 1 << exocyclic.size();
		for(int mask = 0; mask < subsets; mask++) {
			List<Integer> kept = new ArrayList<>();
			List<Integer> hydro = new ArrayList<>(saturated);
			for(int i = 0; i < exocyclic.size(); i++) {
				if((mask & (1 << i)) != 0) {
					kept.add(exocyclic.get(i));
					hydro.remove(exocyclic.get(i));
				}
			}
			int rest = hydro.size() - needed;
			if(rest < 0) {
				continue;
			}
			boolean addedHydrogen = rest % 2 == 1;
			if(addedHydrogen) {
				/*
				 * Added hydrogen is cited with a suffix ketone that is not a hydro position.
				 */
				boolean anchor = false;
				for(int atom : kept) {
					anchor |= suffixKetones.contains(atom);
				}
				if(!anchor) {
					continue;
				}
			}
			for(List<Integer> indicated : combinations(hydro, needed)) {
				java.util.BitSet removed = new java.util.BitSet();
				for(int atom : indicated) {
					removed.set(atom);
				}
				if(maxMatching(graph, eligible, set, removed) * 2 != eligible.size() - indicated.size()) {
					continue;
				}
				List<Integer> remaining = new ArrayList<>(hydro);
				remaining.removeAll(indicated);
				if(addedHydrogen) {
					for(int added : remaining) {
						List<Integer> hydroAtoms = new ArrayList<>(remaining);
						hydroAtoms.remove(Integer.valueOf(added));
						int anchorAtom = -1;
						for(int atom : kept) {
							if(suffixKetones.contains(atom) && (anchorAtom < 0 || base.locant(atom).compareTo(base.locant(anchorAtom)) < 0)) {
								anchorAtom = atom;
							}
						}
						variants.add(create(base, indicated, hydroAtoms, kept.size(), added, anchorAtom));
					}
				} else {
					variants.add(create(base, indicated, remaining, kept.size(), -1, -1));
				}
			}
		}
		return variants;
	}

	private static Variant create(Variant base, List<Integer> indicated, List<Integer> hydro, int kept, int added, int anchor) {

		Variant variant = base.copy();
		for(int atom : indicated) {
			variant.indicatedHydrogen.add(base.locant(atom));
		}
		for(int atom : hydro) {
			variant.hydro.add(base.locant(atom));
		}
		variant.keptOxo = kept;
		if(added >= 0) {
			variant.addedHydrogen = base.locant(added);
			variant.addedHydrogenAnchor = anchor;
		}
		variant.sort();
		return variant;
	}

	private static List<List<Integer>> combinations(List<Integer> items, int k) {

		List<List<Integer>> result = new ArrayList<>();
		combine(items, k, 0, new ArrayList<>(), result);
		return result;
	}

	private static void combine(List<Integer> items, int k, int start, List<Integer> current, List<List<Integer>> result) {

		if(current.size() == k) {
			result.add(new ArrayList<>(current));
			return;
		}
		for(int i = start; i < items.size(); i++) {
			current.add(items.get(i));
			combine(items, k, i + 1, current, result);
			current.remove(current.size() - 1);
		}
	}

	/**
	 * Maximum matching on the ring bonds between eligible atoms (excluding removed atoms).
	 */
	public static int maxMatching(MolGraph graph, List<Integer> eligible, java.util.BitSet set, java.util.BitSet removed) {

		List<Integer> vertices = new ArrayList<>();
		for(int atom : eligible) {
			if(!removed.get(atom)) {
				vertices.add(atom);
			}
		}
		int n = vertices.size();
		if(n > 62) {
			return 0;
		}
		long[] adjacency = new long[n];
		for(int i = 0; i < n; i++) {
			for(int j = 0; j < n; j++) {
				int a = vertices.get(i);
				int b = vertices.get(j);
				if(i != j && graph.isRingBond(a, b) && set.get(b)) {
					adjacency[i] |= 1L << j;
				}
			}
		}
		long all = n == 64 ? -1L : (1L << n) - 1;
		return matching(all, adjacency, new HashMap<>());
	}

	private static int matching(long mask, long[] adjacency, Map<Long, Integer> memo) {

		if(mask == 0) {
			return 0;
		}
		Integer cached = memo.get(mask);
		if(cached != null) {
			return cached;
		}
		int v = Long.numberOfTrailingZeros(mask);
		long rest = mask & ~(1L << v);
		int best = matching(rest, adjacency, memo);
		long candidates = adjacency[v] & rest;
		while(candidates != 0) {
			int u = Long.numberOfTrailingZeros(candidates);
			candidates &= candidates - 1;
			best = Math.max(best, 1 + matching(rest & ~(1L << u), adjacency, memo));
		}
		memo.put(mask, best);
		return best;
	}
}