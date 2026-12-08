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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.openchrom.xxd.identifier.supplier.orthonym.perception.MolGraph;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.NamingException;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.RingSystem;

/**
 * A fused ring system with a retained or systematic fusion name and fixed numbering (P-25).
 * Partially or fully saturated systems are named with hydro prefixes.
 */
public final class FusedParent extends Parent {

	private final RingTemplate template;
	private final List<int[]> mappings;

	private FusedParent(MolGraph graph, int[] atoms, RingTemplate template, List<int[]> mappings) {

		super(graph, atoms);
		this.template = template;
		this.mappings = mappings;
	}

	/**
	 * Returns the fused parent for the ring system or null if no template matches.
	 */
	public static FusedParent match(MolGraph graph, RingSystem ringSystem) {

		for(RingTemplate template : RingTemplate.getTemplates()) {
			if(template.size() != ringSystem.size()) {
				continue;
			}
			int bonds = 0;
			for(int a : ringSystem.getAtoms()) {
				bonds += ringSystem.ringDegree(graph, a);
			}
			if(bonds / 2 != template.bondCount()) {
				continue;
			}
			List<int[]> mappings = isomorphisms(graph, ringSystem, template);
			if(!mappings.isEmpty()) {
				return new FusedParent(graph, ringSystem.getAtoms(), template, mappings);
			}
		}
		return null;
	}

	private static List<int[]> isomorphisms(MolGraph graph, RingSystem ringSystem, RingTemplate template) {

		int n = template.size();
		List<List<Integer>> adjacency = new ArrayList<>();
		for(int i = 0; i < n; i++) {
			adjacency.add(new ArrayList<>());
		}
		for(int[] bond : template.getBonds()) {
			adjacency.get(bond[0]).add(bond[1]);
			adjacency.get(bond[1]).add(bond[0]);
		}
		/*
		 * BFS order of the template atoms.
		 */
		int[] order = new int[n];
		boolean[] seen = new boolean[n];
		Deque<Integer> queue = new ArrayDeque<>();
		queue.add(0);
		seen[0] = true;
		int k = 0;
		while(!queue.isEmpty()) {
			int v = queue.poll();
			order[k++] = v;
			for(int w : adjacency.get(v)) {
				if(!seen[w]) {
					seen[w] = true;
					queue.add(w);
				}
			}
		}
		List<int[]> result = new ArrayList<>();
		int[] mapping = new int[n];
		java.util.Arrays.fill(mapping, -1);
		Map<Integer, Boolean> used = new HashMap<>();
		extend(graph, ringSystem, template, adjacency, order, 0, mapping, used, result);
		return result;
	}

	private static void extend(MolGraph graph, RingSystem ringSystem, RingTemplate template, List<List<Integer>> adjacency, int[] order, int depth, int[] mapping, Map<Integer, Boolean> used, List<int[]> result) {

		if(depth == order.length) {
			result.add(mapping.clone());
			return;
		}
		int v = order[depth];
		List<Integer> candidates = new ArrayList<>();
		int mappedNeighbor = -1;
		for(int w : adjacency.get(v)) {
			if(mapping[w] >= 0) {
				mappedNeighbor = mapping[w];
				break;
			}
		}
		if(mappedNeighbor >= 0) {
			for(int nb : graph.neighbors(mappedNeighbor)) {
				if(ringSystem.contains(nb) && graph.isRingBond(mappedNeighbor, nb)) {
					candidates.add(nb);
				}
			}
		} else {
			for(int atom : ringSystem.getAtoms()) {
				candidates.add(atom);
			}
		}
		for(int atom : candidates) {
			if(used.containsKey(atom)) {
				continue;
			}
			if(!graph.symbol(atom).equals(template.element(v))) {
				continue;
			}
			if(ringSystem.ringDegree(graph, atom) != adjacency.get(v).size()) {
				continue;
			}
			boolean consistent = true;
			for(int w : adjacency.get(v)) {
				if(mapping[w] >= 0 && !graph.isRingBond(atom, mapping[w])) {
					consistent = false;
					break;
				}
			}
			if(!consistent) {
				continue;
			}
			mapping[v] = atom;
			used.put(atom, true);
			extend(graph, ringSystem, template, adjacency, order, depth + 1, mapping, used, result);
			used.remove(atom);
			mapping[v] = -1;
		}
	}

	@Override
	public boolean isRing() {

		return true;
	}

	@Override
	public int ringCount() {

		return template.bondCount() - template.size() + 1;
	}

	@Override
	public boolean isHomogeneous() {

		return false;
	}

	public RingTemplate getTemplate() {

		return template;
	}

	@Override
	public List<Variant> variants(Set<Integer> exocyclicDouble, Set<Integer> suffixKetones) {

		List<Variant> variants = new ArrayList<>();
		for(int[] mapping : mappings) {
			Map<Integer, Locant> map = new HashMap<>();
			for(int i = 0; i < mapping.length; i++) {
				map.put(mapping[i], template.locant(i));
			}
			Variant variant = new Variant(map);
			for(int atom : atoms) {
				if(!graph.isCarbon(atom)) {
					variant.heteroLocants.add(map.get(atom));
				}
			}
			variant.sort();
			variants.addAll(Hydro.variants(graph, atoms, atomSet, variant, exocyclicDouble, suffixKetones));
		}
		return variants;
	}

	@Override
	public String core(Variant variant, boolean omitLocants) throws NamingException {

		String name = template.getName();
		if(!variant.indicatedHydrogen.isEmpty()) {
			name = join(variant.indicatedHydrogen).replace(",", "H,") + "H-" + name;
		}
		return name;
	}
}