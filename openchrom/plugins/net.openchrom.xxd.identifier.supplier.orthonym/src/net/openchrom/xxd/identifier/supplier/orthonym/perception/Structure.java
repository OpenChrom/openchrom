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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Perception of the structure: skeletal atoms, characteristic groups and ring systems.
 * This is the Java counterpart of the perception stage of Orthonym (functional groups,
 * rings, multiple bonds). Every atom must be understood, otherwise the engine declines.
 */
public final class Structure {

	private static final Set<String> ALLOWED_ELEMENTS = Set.of("C", "Si", "N", "O", "S", "F", "Cl", "Br", "I");
	//
	private final MolGraph graph;
	private final boolean[] skeletal;
	private final Group[] groupOf;
	private final boolean[] nitro;
	private final List<Group> groups = new ArrayList<>();
	private final List<RingSystem> ringSystems = new ArrayList<>();
	private final RingSystem[] ringSystemOf;

	private Structure(MolGraph graph) {

		this.graph = graph;
		int n = graph.size();
		skeletal = new boolean[n];
		groupOf = new Group[n];
		nitro = new boolean[n];
		ringSystemOf = new RingSystem[n];
	}

	public static Structure perceive(MolGraph graph) throws NamingException {

		Structure structure = new Structure(graph);
		structure.checkElements();
		structure.detectRingSystems();
		structure.detectNitro();
		structure.detectSkeleton();
		structure.detectCarbonyls();
		structure.detectHeteroatoms();
		structure.checkCharges();
		return structure;
	}

	public MolGraph getGraph() {

		return graph;
	}

	public boolean isSkeletal(int atom) {

		return skeletal[atom];
	}

	public Group groupOf(int atom) {

		return groupOf[atom];
	}

	public boolean isNitro(int atom) {

		return nitro[atom];
	}

	public List<Group> getGroups() {

		return Collections.unmodifiableList(groups);
	}

	public List<RingSystem> getRingSystems() {

		return Collections.unmodifiableList(ringSystems);
	}

	public RingSystem ringSystemOf(int atom) {

		return ringSystemOf[atom];
	}

	/**
	 * The most senior characteristic group type that is present or null.
	 */
	public GroupType getPrincipalType() {

		GroupType principal = null;
		for(Group group : groups) {
			if(principal == null || group.getType().ordinal() < principal.ordinal()) {
				principal = group.getType();
			}
		}
		return principal;
	}

	/**
	 * True if the atom is the carbon atom of a carbon including group (e.g. C of -COOH).
	 */
	public boolean isGroupCarbon(int atom) {

		Group group = groupOf[atom];
		return group != null && group.getCarbon() == atom;
	}

	private void checkElements() throws NamingException {

		for(int i = 0; i < graph.size(); i++) {
			String symbol = graph.symbol(i);
			if(!ALLOWED_ELEMENTS.contains(symbol)) {
				throw new NamingException("Element not supported: " + symbol);
			}
			Integer mass = graph.getContainer().getAtom(i).getMassNumber();
			if(mass != null) {
				throw new NamingException("Isotope labels are not supported.");
			}
		}
		if(graph.getContainer().getSingleElectronCount() > 0) {
			throw new NamingException("Radicals are not supported.");
		}
		boolean hasCarbon = false;
		for(int i = 0; i < graph.size(); i++) {
			hasCarbon |= graph.isCarbon(i);
		}
		if(!hasCarbon) {
			throw new NamingException("Inorganic compounds are not supported.");
		}
	}

	private void detectRingSystems() {

		int n = graph.size();
		int[] parent = new int[n];
		for(int i = 0; i < n; i++) {
			parent[i] = i;
		}
		for(int a = 0; a < n; a++) {
			for(int b : graph.neighbors(a)) {
				if(a < b && graph.isRingBond(a, b)) {
					union(parent, a, b);
				}
			}
		}
		List<List<Integer>> members = new ArrayList<>();
		int[] index = new int[n];
		Arrays.fill(index, -1);
		for(int a = 0; a < n; a++) {
			if(!graph.isRingAtom(a)) {
				continue;
			}
			int root = find(parent, a);
			if(index[root] < 0) {
				index[root] = members.size();
				members.add(new ArrayList<>());
			}
			members.get(index[root]).add(a);
		}
		for(List<Integer> list : members) {
			int[] atoms = list.stream().mapToInt(Integer::intValue).toArray();
			int bonds = 0;
			for(int a : atoms) {
				for(int b : graph.neighbors(a)) {
					if(a < b && graph.isRingBond(a, b)) {
						bonds++;
					}
				}
			}
			RingSystem ringSystem = new RingSystem(atoms, bonds);
			ringSystems.add(ringSystem);
			for(int a : atoms) {
				ringSystemOf[a] = ringSystem;
			}
		}
	}

	private static int find(int[] parent, int x) {

		while(parent[x] != x) {
			parent[x] = parent[parent[x]];
			x = parent[x];
		}
		return x;
	}

	private static void union(int[] parent, int a, int b) {

		int ra = find(parent, a);
		int rb = find(parent, b);
		if(ra != rb) {
			parent[ra] = rb;
		}
	}

	private void detectNitro() throws NamingException {

		for(int i = 0; i < graph.size(); i++) {
			if(!graph.is(i, "N") || graph.isRingAtom(i) || graph.degree(i) != 3) {
				continue;
			}
			List<Integer> oxygens = new ArrayList<>();
			int other = -1;
			for(int nb : graph.neighbors(i)) {
				if(graph.is(nb, "O") && graph.degree(nb) == 1) {
					oxygens.add(nb);
				} else {
					other = nb;
				}
			}
			if(oxygens.size() == 2 && other >= 0) {
				int o1 = oxygens.get(0);
				int o2 = oxygens.get(1);
				int orders = graph.order(i, o1) + graph.order(i, o2);
				boolean charged = graph.charge(i) == 1 && graph.charge(o1) + graph.charge(o2) == -1 && orders == 3;
				boolean neutral = graph.charge(i) == 0 && graph.charge(o1) == 0 && graph.charge(o2) == 0 && orders == 4;
				if(charged || neutral) {
					nitro[i] = true;
					nitro[o1] = true;
					nitro[o2] = true;
				}
			}
		}
	}

	/**
	 * Charges are supported in nitro groups, carboxylate anions and aminium cations only.
	 */
	private void checkCharges() throws NamingException {

		for(int i = 0; i < graph.size(); i++) {
			if(graph.charge(i) == 0 || nitro[i]) {
				continue;
			}
			Group group = groupOf[i];
			boolean anion = group != null && group.getType() == GroupType.CARBOXYLATE && graph.charge(i) == -1;
			boolean cation = group != null && group.getType() == GroupType.AMINIUM && graph.charge(i) == 1;
			if(!anion && !cation) {
				throw new NamingException("Charged species are not supported.");
			}
		}
	}

	private void detectSkeleton() throws NamingException {

		for(int i = 0; i < graph.size(); i++) {
			skeletal[i] = graph.isCarbon(i) || graph.isRingAtom(i) || graph.is(i, "Si");
			if(graph.isRingAtom(i) && !graph.isCarbon(i)) {
				String symbol = graph.symbol(i);
				if(!("N".equals(symbol) || "O".equals(symbol) || "S".equals(symbol))) {
					throw new NamingException("Ring heteroatom not supported: " + symbol);
				}
				int valence = graph.hydrogens(i);
				for(int nb : graph.neighbors(i)) {
					valence += graph.order(i, nb);
					if(!graph.isRingBond(i, nb) && graph.order(i, nb) > 1) {
						throw new NamingException("Exocyclic multiple bond at a ring heteroatom is not supported.");
					}
				}
				int expected = "N".equals(symbol) ? 3 : 2;
				if(valence != expected) {
					throw new NamingException("Unusual valence of a ring heteroatom.");
				}
			}
		}
		for(int i = 0; i < graph.size(); i++) {
			if(graph.is(i, "Si")) {
				int valence = graph.hydrogens(i);
				for(int nb : graph.neighbors(i)) {
					if(graph.order(i, nb) != 1 || graph.is(nb, "Si") || graph.is(nb, "N")) {
						throw new NamingException("Only Si-C, Si-O, Si-S and Si-halogen single bonds are supported.");
					}
					valence++;
				}
				if(valence != 4) {
					throw new NamingException("Unusual silicon valence.");
				}
				continue;
			}
			if(!graph.isCarbon(i)) {
				continue;
			}
			int valence = graph.hydrogens(i);
			for(int nb : graph.neighbors(i)) {
				valence += graph.order(i, nb);
			}
			if(valence != 4) {
				throw new NamingException("Unusual carbon valence.");
			}
		}
	}

	private void detectCarbonyls() throws NamingException {

		for(int c = 0; c < graph.size(); c++) {
			if(!graph.isCarbon(c)) {
				continue;
			}
			int oxo = -1;
			int nitrileN = -1;
			for(int nb : graph.neighbors(c)) {
				int order = graph.order(c, nb);
				if(graph.isRingBond(c, nb)) {
					continue;
				}
				if(order == 2 && graph.is(nb, "O") && graph.degree(nb) == 1) {
					oxo = nb;
				} else if(order == 3 && graph.is(nb, "N") && graph.degree(nb) == 1) {
					nitrileN = nb;
				} else if(order >= 2 && !graph.isCarbon(nb)) {
					throw new NamingException("Multiple bond from carbon to " + graph.symbol(nb) + " is not supported.");
				}
			}
			if(graph.isRingAtom(c)) {
				if(oxo >= 0) {
					register(new Group(GroupType.KETONE, -1, new int[]{c}, new int[]{oxo}, -1, -1, -1));
				}
				continue;
			}
			if(nitrileN >= 0) {
				if(countSkeletalNeighbors(c, nitrileN) > 1) {
					throw new NamingException("Unexpected nitrile.");
				}
				register(new Group(GroupType.NITRILE, c, new int[]{c}, new int[]{nitrileN}, -1, -1, -1));
				continue;
			}
			if(oxo < 0) {
				continue;
			}
			List<Integer> heteros = new ArrayList<>();
			int skeletalNeighbors = 0;
			for(int nb : graph.neighbors(c)) {
				if(nb == oxo) {
					continue;
				}
				if(graph.order(c, nb) != 1) {
					throw new NamingException("Cumulated double bonds are not supported.");
				}
				if(graph.isCarbon(nb) || graph.isRingAtom(nb)) {
					skeletalNeighbors++;
				} else {
					heteros.add(nb);
				}
			}
			if(heteros.size() > 1) {
				throw new NamingException("Carbonic acid derivatives are not supported.");
			}
			if(heteros.isEmpty()) {
				if(skeletalNeighbors >= 2) {
					register(new Group(GroupType.KETONE, -1, new int[]{c}, new int[]{oxo}, -1, -1, -1));
				} else {
					register(new Group(GroupType.ALDEHYDE, c, new int[]{c}, new int[]{oxo}, -1, -1, -1));
				}
				continue;
			}
			int hetero = heteros.get(0);
			if(graph.is(hetero, "O")) {
				if(graph.degree(hetero) == 1 && graph.charge(hetero) == -1) {
					register(new Group(GroupType.CARBOXYLATE, c, new int[]{c}, new int[]{oxo, hetero}, -1, -1, -1));
				} else if(graph.degree(hetero) == 1) {
					register(new Group(GroupType.ACID, c, new int[]{c}, new int[]{oxo, hetero}, -1, -1, -1));
				} else if(graph.degree(hetero) == 2) {
					int other = otherNeighbor(hetero, c);
					if(!(graph.isCarbon(other) || graph.is(other, "Si")) || hasExocyclicOxo(other)) {
						throw new NamingException("Anhydrides and peroxy compounds are not supported.");
					}
					register(new Group(GroupType.ESTER, c, new int[]{c}, new int[]{oxo, hetero}, -1, hetero, -1));
				} else {
					throw new NamingException("Unexpected oxygen.");
				}
			} else if(graph.is(hetero, "N")) {
				if(groupOf[hetero] != null || nitro[hetero]) {
					throw new NamingException("Imides are not supported.");
				}
				for(int nb : graph.neighbors(hetero)) {
					if(graph.order(hetero, nb) != 1) {
						throw new NamingException("Unexpected amide nitrogen.");
					}
					if(nb != c && !graph.isCarbon(nb)) {
						throw new NamingException("N-heteroatom amides are not supported.");
					}
					if(nb != c && hasExocyclicOxo(nb) && !graph.isRingAtom(nb)) {
						throw new NamingException("Imides are not supported.");
					}
				}
				register(new Group(GroupType.AMIDE, c, new int[]{c}, new int[]{oxo, hetero}, hetero, -1, -1));
			} else if(graph.isHalogen(hetero)) {
				register(new Group(GroupType.ACID_HALIDE, c, new int[]{c}, new int[]{oxo, hetero}, -1, -1, hetero));
			} else {
				throw new NamingException("Thio acids are not supported.");
			}
		}
	}

	private void detectHeteroatoms() throws NamingException {

		for(int i = 0; i < graph.size(); i++) {
			if(skeletal[i] || groupOf[i] != null || nitro[i]) {
				continue;
			}
			String symbol = graph.symbol(i);
			int[] nbs = graph.neighbors(i);
			if(graph.isHalogen(i)) {
				if(nbs.length != 1 || !skeletal[nbs[0]]) {
					throw new NamingException("Unexpected halogen.");
				}
				continue;
			}
			if("O".equals(symbol) || "S".equals(symbol)) {
				if(nbs.length == 1) {
					int nb = nbs[0];
					if(graph.order(i, nb) != 1) {
						throw new NamingException("Unexpected " + symbol + "=X bond.");
					}
					if(graph.isCarbon(nb)) {
						GroupType type = "O".equals(symbol) ? GroupType.ALCOHOL : GroupType.THIOL;
						register(new Group(type, -1, new int[]{nb}, new int[]{i}, -1, -1, -1));
					} else if(!skeletal[nb]) {
						throw new NamingException("Unexpected heteroatom chain.");
					}
				} else if(nbs.length == 2) {
					for(int nb : nbs) {
						if(!(graph.isCarbon(nb) || graph.is(nb, "Si")) || graph.order(i, nb) != 1) {
							throw new NamingException("Unexpected " + symbol + " linkage.");
						}
					}
				} else {
					throw new NamingException("Unexpected " + symbol + " valence.");
				}
				continue;
			}
			if("N".equals(symbol)) {
				List<Integer> anchors = new ArrayList<>();
				for(int nb : nbs) {
					if(graph.order(i, nb) != 1) {
						throw new NamingException("Imines and azo compounds are not supported.");
					}
					if(!graph.isCarbon(nb) || isGroupCarbon(nb)) {
						throw new NamingException("Unexpected nitrogen substitution.");
					}
					anchors.add(nb);
				}
				if(anchors.isEmpty()) {
					throw new NamingException("Unexpected nitrogen.");
				}
				if(graph.charge(i) == 1) {
					if(graph.hydrogens(i) + nbs.length != 4) {
						throw new NamingException("Unexpected nitrogen cation.");
					}
					register(new Group(GroupType.AMINIUM, -1, anchors.stream().mapToInt(Integer::intValue).toArray(), new int[]{i}, i, -1, -1));
					continue;
				}
				register(new Group(GroupType.AMINE, -1, anchors.stream().mapToInt(Integer::intValue).toArray(), new int[]{i}, i, -1, -1));
				continue;
			}
			throw new NamingException("Unexpected atom: " + symbol);
		}
	}

	private void register(Group group) throws NamingException {

		for(int atom : group.getAtoms()) {
			if(groupOf[atom] != null) {
				throw new NamingException("Overlapping characteristic groups.");
			}
			groupOf[atom] = group;
		}
		if(group.getCarbon() >= 0) {
			if(groupOf[group.getCarbon()] != null) {
				throw new NamingException("Overlapping characteristic groups.");
			}
			groupOf[group.getCarbon()] = group;
		}
		groups.add(group);
	}

	private int countSkeletalNeighbors(int atom, int exclude) {

		int count = 0;
		for(int nb : graph.neighbors(atom)) {
			if(nb != exclude && (graph.isCarbon(nb) || graph.isRingAtom(nb))) {
				count++;
			}
		}
		return count;
	}

	private int otherNeighbor(int atom, int exclude) {

		for(int nb : graph.neighbors(atom)) {
			if(nb != exclude) {
				return nb;
			}
		}
		return -1;
	}

	private boolean hasExocyclicOxo(int atom) {

		for(int nb : graph.neighbors(atom)) {
			if(graph.is(nb, "O") && graph.order(atom, nb) == 2) {
				return true;
			}
		}
		return false;
	}
}