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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import net.openchrom.xxd.identifier.supplier.orthonym.perception.MolGraph;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.NamingException;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.RingSystem;

/**
 * Bicyclic von Baeyer systems (P-23, e.g. bicyclo[2.2.1]heptane) and monospiro systems
 * (P-24, e.g. spiro[4.5]decane). Heteroatoms are expressed by replacement prefixes.
 */
public final class PolycycleParent extends Parent {

	private final boolean spiro;
	private final String descriptor;
	private final List<int[]> numberings = new ArrayList<>();

	private PolycycleParent(MolGraph graph, int[] atoms, boolean spiro, String descriptor) {

		super(graph, atoms);
		this.spiro = spiro;
		this.descriptor = descriptor;
	}

	/**
	 * Returns the von Baeyer or spiro parent for a two-ring system, or null.
	 */
	public static PolycycleParent create(MolGraph graph, RingSystem ringSystem) {

		if(ringSystem.getRingCount() != 2) {
			return null;
		}
		List<Integer> branch = new ArrayList<>();
		List<Integer> spiroAtoms = new ArrayList<>();
		for(int atom : ringSystem.getAtoms()) {
			int degree = ringSystem.ringDegree(graph, atom);
			if(degree == 3) {
				branch.add(atom);
			} else if(degree == 4) {
				spiroAtoms.add(atom);
			} else if(degree != 2) {
				return null;
			}
		}
		if(branch.size() == 2 && spiroAtoms.isEmpty()) {
			return bicyclo(graph, ringSystem, branch.get(0), branch.get(1));
		}
		if(branch.isEmpty() && spiroAtoms.size() == 1) {
			return spiro(graph, ringSystem, spiroAtoms.get(0));
		}
		return null;
	}

	private static List<Integer> walk(MolGraph graph, RingSystem ringSystem, int start, int first, int stop) {

		List<Integer> path = new ArrayList<>();
		int previous = start;
		int current = first;
		while(current != stop) {
			path.add(current);
			int next = -1;
			for(int nb : graph.neighbors(current)) {
				if(nb != previous && ringSystem.contains(nb) && graph.isRingBond(current, nb)) {
					next = nb;
					break;
				}
			}
			previous = current;
			current = next;
			if(current < 0 || path.size() > ringSystem.size()) {
				return null;
			}
		}
		return path;
	}

	private static PolycycleParent bicyclo(MolGraph graph, RingSystem ringSystem, int h1, int h2) {

		List<List<Integer>> bridges = new ArrayList<>();
		for(int nb : graph.neighbors(h1)) {
			if(!ringSystem.contains(nb) || !graph.isRingBond(h1, nb)) {
				continue;
			}
			if(nb == h2) {
				bridges.add(new ArrayList<>());
			} else {
				List<Integer> path = walk(graph, ringSystem, h1, nb, h2);
				if(path == null) {
					return null;
				}
				bridges.add(path);
			}
		}
		if(bridges.size() != 3) {
			return null;
		}
		bridges.sort((a, b) -> Integer.compare(b.size(), a.size()));
		String descriptor = "bicyclo[" + bridges.get(0).size() + "." + bridges.get(1).size() + "." + bridges.get(2).size() + "]";
		PolycycleParent parent = new PolycycleParent(graph, ringSystem.getAtoms(), false, descriptor);
		int[][] permutations = {{0, 1, 2}, {0, 2, 1}, {1, 0, 2}, {1, 2, 0}, {2, 0, 1}, {2, 1, 0}};
		for(int[] permutation : permutations) {
			List<Integer> main = bridges.get(permutation[0]);
			List<Integer> second = bridges.get(permutation[1]);
			List<Integer> third = bridges.get(permutation[2]);
			if(main.size() < second.size() || second.size() < third.size()) {
				continue;
			}
			for(int s = 0; s < 2; s++) {
				int start = s == 0 ? h1 : h2;
				int end = s == 0 ? h2 : h1;
				List<Integer> order = new ArrayList<>();
				order.add(start);
				order.addAll(oriented(main, s == 0));
				order.add(end);
				order.addAll(oriented(second, s != 0));
				order.addAll(oriented(third, s == 0));
				parent.numberings.add(order.stream().mapToInt(Integer::intValue).toArray());
			}
		}
		return parent;
	}

	private static List<Integer> oriented(List<Integer> path, boolean forward) {

		List<Integer> list = new ArrayList<>(path);
		if(!forward) {
			Collections.reverse(list);
		}
		return list;
	}

	private static PolycycleParent spiro(MolGraph graph, RingSystem ringSystem, int center) {

		List<List<Integer>> rings = new ArrayList<>();
		List<Integer> used = new ArrayList<>();
		for(int nb : graph.neighbors(center)) {
			if(!ringSystem.contains(nb) || !graph.isRingBond(center, nb) || used.contains(nb)) {
				continue;
			}
			List<Integer> path = walk(graph, ringSystem, center, nb, center);
			if(path == null) {
				return null;
			}
			used.addAll(path);
			rings.add(path);
		}
		if(rings.size() != 2) {
			return null;
		}
		rings.sort((a, b) -> Integer.compare(a.size(), b.size()));
		String descriptor = "spiro[" + rings.get(0).size() + "." + rings.get(1).size() + "]";
		PolycycleParent parent = new PolycycleParent(graph, ringSystem.getAtoms(), true, descriptor);
		for(int first = 0; first < 2; first++) {
			List<Integer> small = rings.get(first);
			List<Integer> large = rings.get(1 - first);
			if(small.size() > large.size()) {
				continue;
			}
			for(int d1 = 0; d1 < 2; d1++) {
				for(int d2 = 0; d2 < 2; d2++) {
					List<Integer> order = new ArrayList<>(oriented(small, d1 == 0));
					order.add(center);
					order.addAll(oriented(large, d2 == 0));
					parent.numberings.add(order.stream().mapToInt(Integer::intValue).toArray());
				}
			}
		}
		return parent;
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
		for(int[] numbering : numberings) {
			Map<Integer, Locant> map = new HashMap<>();
			for(int i = 0; i < numbering.length; i++) {
				map.put(numbering[i], Locant.of(i + 1));
			}
			Variant variant = new Variant(map);
			for(int atom : atoms) {
				if(!graph.isCarbon(atom)) {
					variant.heteroLocants.add(map.get(atom));
				}
			}
			for(String symbol : HeteroNames.SENIORITY) {
				List<Locant> list = new ArrayList<>();
				for(int atom : atoms) {
					if(graph.is(atom, symbol)) {
						list.add(map.get(atom));
					}
				}
				Collections.sort(list);
				variant.heteroOrderLocants.addAll(list);
			}
			for(int a : atoms) {
				for(int b : graph.neighbors(a)) {
					if(a < b && atomSet.get(b) && graph.order(a, b) > 1) {
						Locant la = map.get(a);
						Locant lb = map.get(b);
						boolean consecutive = Math.abs(la.getNumber() - lb.getNumber()) == 1;
						Locant locant = bondLocant(la, lb, consecutive);
						if(graph.order(a, b) == 2) {
							variant.enes.add(locant);
						} else {
							variant.ynes.add(locant);
						}
					}
				}
			}
			variant.sort();
			variants.add(variant);
		}
		return variants;
	}

	@Override
	public String core(Variant variant, boolean omitLocants) throws NamingException {

		TreeMap<Locant, String> heteroatoms = new TreeMap<>();
		for(int atom : atoms) {
			if(!graph.isCarbon(atom)) {
				heteroatoms.put(variant.locant(atom), graph.symbol(atom));
			}
		}
		String prefix = heteroatoms.isEmpty() ? "" : HeteroNames.replacement(heteroatoms);
		String name = unsaturated(descriptor + Numerals.alkaneStem(atoms.length), variant.enes, variant.ynes, false);
		return prefix + name;
	}

	public boolean isSpiro() {

		return spiro;
	}
}