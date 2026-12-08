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
import java.util.TreeMap;

import net.openchrom.xxd.identifier.supplier.orthonym.perception.MolGraph;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.NamingException;

/**
 * A monocycle: benzene, cycloalkanes/cycloalkenes (P-22.1) or heteromonocycles (P-22.2).
 */
public final class MonocycleParent extends Parent {

	private final int[] cycle;
	private final boolean carbocycle;
	private final boolean benzene;
	private final boolean saturated;

	public MonocycleParent(MolGraph graph, int[] ringAtoms) throws NamingException {

		super(graph, ringAtoms);
		cycle = order(graph, ringAtoms);
		boolean carbon = true;
		for(int atom : atoms) {
			carbon &= graph.isCarbon(atom);
		}
		carbocycle = carbon;
		int doubles = doubleBondCount();
		benzene = carbon && atoms.length == 6 && doubles == 3;
		saturated = multipleBondCount() == 0;
	}

	private static int[] order(MolGraph graph, int[] atoms) throws NamingException {

		java.util.BitSet set = new java.util.BitSet();
		for(int atom : atoms) {
			set.set(atom);
		}
		int[] cycle = new int[atoms.length];
		cycle[0] = atoms[0];
		int previous = -1;
		for(int i = 1; i < atoms.length; i++) {
			int current = cycle[i - 1];
			int next = -1;
			for(int nb : graph.neighbors(current)) {
				if(set.get(nb) && nb != previous && graph.isRingBond(current, nb) && (i < 2 || nb != cycle[0])) {
					next = nb;
					break;
				}
			}
			if(next < 0) {
				throw new NamingException("Ring perception failed.");
			}
			previous = current;
			cycle[i] = next;
		}
		return cycle;
	}

	/**
	 * Ring atoms in cyclic order starting at the given atom.
	 */
	public int[] cycleFrom(int start) {

		int n = cycle.length;
		int offset = 0;
		while(offset < n && cycle[offset] != start) {
			offset++;
		}
		int[] rotated = new int[n];
		for(int i = 0; i < n; i++) {
			rotated[i] = cycle[(offset + i) % n];
		}
		return rotated;
	}

	@Override
	public boolean isRing() {

		return true;
	}

	@Override
	public int ringCount() {

		return 1;
	}

	@Override
	public boolean isBenzene() {

		return benzene;
	}

	@Override
	public boolean isHomogeneous() {

		return carbocycle;
	}

	@Override
	public boolean isSaturatedHydrocarbon() {

		return carbocycle && saturated;
	}

	public boolean isCarbocycle() {

		return carbocycle;
	}

	@Override
	public List<Variant> variants(Set<Integer> exocyclicDouble, Set<Integer> suffixKetones) {

		List<Variant> variants = new ArrayList<>();
		int n = cycle.length;
		for(int start = 0; start < n; start++) {
			for(int direction = -1; direction <= 1; direction += 2) {
				Map<Integer, Locant> map = new HashMap<>();
				for(int i = 0; i < n; i++) {
					int atom = cycle[Math.floorMod(start + direction * i, n)];
					map.put(atom, Locant.of(i + 1));
				}
				Variant variant = new Variant(map);
				for(int atom : cycle) {
					if(!graph.isCarbon(atom)) {
						variant.heteroLocants.add(map.get(atom));
					}
				}
				variant.sort();
				for(String symbol : HeteroNames.SENIORITY) {
					List<Locant> list = new ArrayList<>();
					for(int atom : cycle) {
						if(graph.is(atom, symbol)) {
							list.add(map.get(atom));
						}
					}
					java.util.Collections.sort(list);
					variant.heteroOrderLocants.addAll(list);
				}
				if(carbocycle || saturated) {
					if(!benzene) {
						addMultipleBonds(variant, map);
					}
					variants.add(variant);
				} else {
					variants.addAll(Hydro.variants(graph, atoms, atomSet, variant, exocyclicDouble, suffixKetones));
				}
			}
		}
		return variants;
	}

	private void addMultipleBonds(Variant variant, Map<Integer, Locant> map) {

		int n = cycle.length;
		for(int i = 0; i < n; i++) {
			int a = cycle[i];
			int b = cycle[(i + 1) % n];
			int order = graph.order(a, b);
			if(order < 2) {
				continue;
			}
			Locant la = map.get(a);
			Locant lb = map.get(b);
			boolean consecutive = Math.abs(la.getNumber() - lb.getNumber()) == 1;
			Locant locant = bondLocant(la, lb, consecutive);
			if(order == 2) {
				variant.enes.add(locant);
			} else {
				variant.ynes.add(locant);
			}
		}
		variant.sort();
	}

	@Override
	public String core(Variant variant, boolean omitLocants) throws NamingException {

		if(benzene) {
			return "benzene";
		}
		if(carbocycle) {
			return unsaturated("cyclo" + Numerals.alkaneStem(cycle.length), variant.enes, variant.ynes, omitLocants);
		}
		TreeMap<Locant, String> heteroatoms = new TreeMap<>();
		for(int atom : cycle) {
			if(!graph.isCarbon(atom)) {
				heteroatoms.put(variant.locant(atom), graph.symbol(atom));
			}
		}
		String name = HeteroNames.monocycle(cycle.length, heteroatoms, saturated);
		if(!variant.indicatedHydrogen.isEmpty()) {
			name = join(variant.indicatedHydrogen).replace(",", "H,") + "H-" + name;
		}
		return name;
	}
}