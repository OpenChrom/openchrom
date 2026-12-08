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

import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.openscience.cdk.graph.Cycles;
import org.openscience.cdk.interfaces.IAtom;
import org.openscience.cdk.interfaces.IAtomContainer;
import org.openscience.cdk.interfaces.IBond;

/**
 * A light, index based view on a hydrogen-suppressed, kekulized CDK molecule.
 * All naming rules work on this graph. Bond orders are the Kekulé orders,
 * aromaticity flags are not used by the naming rules.
 */
public final class MolGraph {

	private final IAtomContainer container;
	private final int size;
	private final String[] symbols;
	private final int[] hydrogens;
	private final int[] charges;
	private final int[][] neighbors;
	private final int[][] orders;
	private final boolean[] ringAtoms;
	private final Set<Long> ringBonds = new HashSet<>();

	public MolGraph(IAtomContainer container) {

		this.container = container;
		Cycles.markRingAtomsAndBonds(container);
		size = container.getAtomCount();
		symbols = new String[size];
		hydrogens = new int[size];
		charges = new int[size];
		ringAtoms = new boolean[size];
		List<List<Integer>> nbrs = new ArrayList<>();
		List<List<Integer>> ords = new ArrayList<>();
		for(int i = 0; i < size; i++) {
			IAtom atom = container.getAtom(i);
			symbols[i] = atom.getSymbol();
			Integer h = atom.getImplicitHydrogenCount();
			hydrogens[i] = h == null ? 0 : h;
			Integer c = atom.getFormalCharge();
			charges[i] = c == null ? 0 : c;
			ringAtoms[i] = atom.isInRing();
			nbrs.add(new ArrayList<>());
			ords.add(new ArrayList<>());
		}
		for(IBond bond : container.bonds()) {
			int a = bond.getBegin().getIndex();
			int b = bond.getEnd().getIndex();
			int order = bond.getOrder() == null || bond.getOrder() == IBond.Order.UNSET ? 1 : bond.getOrder().numeric();
			nbrs.get(a).add(b);
			nbrs.get(b).add(a);
			ords.get(a).add(order);
			ords.get(b).add(order);
			if(bond.isInRing()) {
				ringBonds.add(key(a, b));
			}
		}
		neighbors = new int[size][];
		orders = new int[size][];
		for(int i = 0; i < size; i++) {
			neighbors[i] = nbrs.get(i).stream().mapToInt(Integer::intValue).toArray();
			orders[i] = ords.get(i).stream().mapToInt(Integer::intValue).toArray();
		}
	}

	public IAtomContainer getContainer() {

		return container;
	}

	public int size() {

		return size;
	}

	public String symbol(int atom) {

		return symbols[atom];
	}

	public boolean is(int atom, String symbol) {

		return symbols[atom].equals(symbol);
	}

	public boolean isCarbon(int atom) {

		return "C".equals(symbols[atom]);
	}

	public boolean isHalogen(int atom) {

		String s = symbols[atom];
		return "F".equals(s) || "Cl".equals(s) || "Br".equals(s) || "I".equals(s);
	}

	public int hydrogens(int atom) {

		return hydrogens[atom];
	}

	public int charge(int atom) {

		return charges[atom];
	}

	public int[] neighbors(int atom) {

		return neighbors[atom];
	}

	public int degree(int atom) {

		return neighbors[atom].length;
	}

	public boolean isRingAtom(int atom) {

		return ringAtoms[atom];
	}

	public boolean isRingBond(int a, int b) {

		return ringBonds.contains(key(a, b));
	}

	/**
	 * Returns the bond order between a and b or 0 if not bonded.
	 */
	public int order(int a, int b) {

		int[] n = neighbors[a];
		for(int i = 0; i < n.length; i++) {
			if(n[i] == b) {
				return orders[a][i];
			}
		}
		return 0;
	}

	public boolean bonded(int a, int b) {

		return order(a, b) > 0;
	}

	/**
	 * Returns the atoms reachable from start without passing the atom 'blocked'.
	 */
	public BitSet branch(int start, int blocked) {

		BitSet visited = new BitSet(size);
		List<Integer> stack = new ArrayList<>();
		stack.add(start);
		visited.set(start);
		while(!stack.isEmpty()) {
			int atom = stack.remove(stack.size() - 1);
			for(int n : neighbors[atom]) {
				if(n != blocked && !visited.get(n)) {
					visited.set(n);
					stack.add(n);
				}
			}
		}
		return visited;
	}

	public static long key(int a, int b) {

		int lo = Math.min(a, b);
		int hi = Math.max(a, b);
		return ((long)lo << 32) | hi;
	}
}