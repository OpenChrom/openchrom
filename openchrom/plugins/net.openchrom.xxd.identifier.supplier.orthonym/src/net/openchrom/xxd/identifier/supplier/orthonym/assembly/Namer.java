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
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.openchrom.xxd.identifier.supplier.orthonym.perception.Group;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.GroupType;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.MolGraph;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.NamingException;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.RingSystem;
import net.openchrom.xxd.identifier.supplier.orthonym.perception.Structure;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.BiphenylParent;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.ChainParent;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.FusedParent;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.Locant;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.MonocycleParent;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.Numerals;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.Parent;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.PolycycleParent;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.SilaneParent;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.Variant;

/**
 * The general substitutive naming pipeline (P-44, P-45, P-31): selection of the senior parent
 * hydride, numbering, naming of the substituents (recursively) and assembly of the name.
 * The namer returns a ranked list of candidate names. Every candidate still has to pass the
 * checks of the validation stage before it may be emitted.
 */
public final class Namer {

	private static final int MAX_CANDIDATES = 12;
	private static final int VARIANTS_PER_PARENT = 6;
	private static final int MAX_DEPTH = 40;
	private static final Pattern CONTRACTED_OXY = Pattern.compile("(.*?)(meth|eth|prop|but|phen)yl");
	//
	private final Structure structure;
	private final MolGraph graph;
	private final Stereo stereo;
	private final Map<Long, Sub> cache = new HashMap<>();
	private final Map<RingSystem, Parent> ringParents = new HashMap<>();
	private int depth = 0;

	private enum Ending {
		SUFFIX, // whole molecule
		YL, // substituent prefix
		CARBONYL, // ring-C(=O)- substituent, e.g. cyclohexanecarbonyl
		AMIDO // R-C(=O)-NH- substituent, e.g. acetamido, benzamido
	}

	private static final class Entry {

		private final int atom;
		private final Sub sub;
		private final int root;
		private final int order;

		Entry(int atom, Sub sub, int root, int order) {

			this.atom = atom;
			this.sub = sub;
			this.root = root;
			this.order = order;
		}
	}

	private static final class Analysis {

		private GroupType suffixType = null;
		private boolean carbonInParent = false;
		private final List<Integer> suffixAnchors = new ArrayList<>();
		private final List<Entry> prefixes = new ArrayList<>();
		private final List<Sub> nitrogenPrefixes = new ArrayList<>();
		private final List<Sub> esterAlkyls = new ArrayList<>();
		private final List<Integer> halides = new ArrayList<>();
		private final Set<Integer> exocyclicDouble = new HashSet<>();
		private final Set<Integer> suffixKetones = new HashSet<>();
	}

	private static final class Evaluation {

		private final Parent parent;
		private final Analysis analysis;
		private final List<Variant> ranked;
		private final int tier;

		Evaluation(Parent parent, Analysis analysis, List<Variant> ranked, int tier) {

			this.parent = parent;
			this.analysis = analysis;
			this.ranked = ranked;
			this.tier = tier;
		}
	}

	private static final class Request {

		private final BitSet fragment;
		private final int root;
		private final int order;
		private final GroupType principal;
		private final Ending ending;

		Request(BitSet fragment, int root, int order, GroupType principal, Ending ending) {

			this.fragment = fragment;
			this.root = root;
			this.order = order;
			this.principal = principal;
			this.ending = ending;
		}
	}

	public Namer(Structure structure, Stereo stereo) {

		this.structure = structure;
		this.graph = structure.getGraph();
		this.stereo = stereo;
	}

	/**
	 * Ranked candidate names of the whole structure. Stereodescriptors are placeholders (see {@link Stereo#mark(int)}).
	 */
	public List<String> name() throws NamingException {

		BitSet all = new BitSet();
		all.set(0, graph.size());
		checkConnected(all);
		Request request = new Request(all, -1, 0, structure.getPrincipalType(), Ending.SUFFIX);
		List<Evaluation> evaluations = evaluate(request, 2);
		Set<String> names = new LinkedHashSet<>();
		NamingException last = null;
		for(Evaluation evaluation : evaluations) {
			int count = 0;
			for(Variant variant : evaluation.ranked) {
				if(count >= VARIANTS_PER_PARENT || names.size() >= MAX_CANDIDATES) {
					break;
				}
				try {
					names.add(renderWhole(evaluation, variant));
					count++;
				} catch(NamingException e) {
					last = e;
				}
			}
		}
		if(names.isEmpty()) {
			throw last != null ? last : new NamingException("No parent hydride found.");
		}
		return new ArrayList<>(names);
	}

	private void checkConnected(BitSet all) throws NamingException {

		BitSet reached = graph.branch(0, -1);
		if(reached.cardinality() != all.cardinality()) {
			throw new NamingException("Multi-component structures are not supported.");
		}
	}

	/*
	 * ------------------------------------------------------------------
	 * Parent selection
	 * ------------------------------------------------------------------
	 */
	private List<Evaluation> evaluate(Request request, int tiers) throws NamingException {

		List<Parent> parents = candidates(request);
		if(parents.isEmpty()) {
			throw new NamingException("No parent hydride found.");
		}
		parents.sort((a, b) -> preCompare(a, b, request));
		List<Evaluation> evaluations = new ArrayList<>();
		int tier = 0;
		Parent previous = null;
		NamingException last = null;
		for(Parent parent : parents) {
			if(previous != null && preCompare(previous, parent, request) != 0) {
				tier++;
				if(tier >= tiers) {
					break;
				}
			}
			previous = parent;
			try {
				Analysis analysis = analyze(parent, request);
				List<Variant> variants = parent.variants(analysis.exocyclicDouble, analysis.suffixKetones);
				if(variants.isEmpty()) {
					continue;
				}
				variants.sort((a, b) -> compare(analysis, a, analysis, b, request));
				evaluations.add(new Evaluation(parent, analysis, variants, tier));
			} catch(NamingException e) {
				last = e;
			}
		}
		if(evaluations.isEmpty()) {
			throw last != null ? last : new NamingException("No parent hydride could be numbered.");
		}
		evaluations.sort((a, b) -> {
			int c = Integer.compare(a.tier, b.tier);
			if(c != 0) {
				return c;
			}
			return compare(a.analysis, a.ranked.get(0), b.analysis, b.ranked.get(0), request);
		});
		return evaluations;
	}

	private List<Parent> candidates(Request request) throws NamingException {

		List<Parent> parents = new ArrayList<>();
		if(request.root >= 0 && graph.isRingAtom(request.root)) {
			parents.add(ringParent(structure.ringSystemOf(request.root)));
			return parents;
		}
		if(request.root >= 0 && graph.is(request.root, "Si")) {
			parents.add(new SilaneParent(graph, request.root));
			return parents;
		}
		if(request.root < 0) {
			for(RingSystem ringSystem : structure.getRingSystems()) {
				parents.add(ringParent(ringSystem));
			}
			parents.addAll(biphenyls());
			for(int atom = request.fragment.nextSetBit(0); atom >= 0; atom = request.fragment.nextSetBit(atom + 1)) {
				if(graph.is(atom, "Si")) {
					parents.add(new SilaneParent(graph, atom));
				}
			}
		}
		parents.addAll(chains(request));
		return parents;
	}

	/**
	 * Ring assemblies of two benzene rings joined by a single bond (1,1'-biphenyl, P-28).
	 */
	private List<Parent> biphenyls() throws NamingException {

		List<Parent> list = new ArrayList<>();
		List<RingSystem> systems = structure.getRingSystems();
		for(RingSystem ringSystem : systems) {
			if(ringSystem.getRingCount() != 1 || !ringParent(ringSystem).isBenzene()) {
				continue;
			}
			for(int a : ringSystem.getAtoms()) {
				for(int b : graph.neighbors(a)) {
					if(a > b || graph.isRingBond(a, b) || !graph.isRingAtom(b) || graph.order(a, b) != 1) {
						continue;
					}
					RingSystem other = structure.ringSystemOf(b);
					if(other == ringSystem || other.getRingCount() != 1 || !ringParent(other).isBenzene()) {
						continue;
					}
					int[] ringA = ((MonocycleParent)ringParent(ringSystem)).cycleFrom(a);
					int[] ringB = ((MonocycleParent)ringParent(other)).cycleFrom(b);
					list.add(new BiphenylParent(graph, ringA, ringB));
				}
			}
		}
		return list;
	}

	private Parent ringParent(RingSystem ringSystem) throws NamingException {

		Parent parent = ringParents.get(ringSystem);
		if(parent != null) {
			return parent;
		}
		if(ringSystem.getRingCount() == 1) {
			parent = new MonocycleParent(graph, ringSystem.getAtoms());
		} else {
			parent = FusedParent.match(graph, ringSystem);
			if(parent == null) {
				parent = PolycycleParent.create(graph, ringSystem);
			}
		}
		if(parent == null) {
			throw new NamingException("Ring system not supported (" + ringSystem.size() + " atoms, " + ringSystem.getRingCount() + " rings).");
		}
		ringParents.put(ringSystem, parent);
		return parent;
	}

	private boolean chainAtom(int atom, Request request) {

		if(!request.fragment.get(atom) || !graph.isCarbon(atom) || graph.isRingAtom(atom)) {
			return false;
		}
		if(atom == request.root) {
			return true;
		}
		Group group = structure.groupOf(atom);
		if(group != null && group.getCarbon() == atom) {
			GroupType type = group.getType();
			/*
			 * The carbon atoms of amides and esters that are not cited as suffix may be part of the
			 * parent chain; they are then expressed by prefixes: 5-amino-5-oxopentanoic acid (P-44.1.1).
			 */
			return type == request.principal || type == GroupType.ALDEHYDE || type == GroupType.AMIDE || type == GroupType.ESTER;
		}
		return true;
	}

	private List<Parent> chains(Request request) {

		List<Integer> allowed = new ArrayList<>();
		for(int atom = request.fragment.nextSetBit(0); atom >= 0; atom = request.fragment.nextSetBit(atom + 1)) {
			if(chainAtom(atom, request)) {
				allowed.add(atom);
			}
		}
		Map<Integer, List<Integer>> forest = new HashMap<>();
		for(int atom : allowed) {
			List<Integer> list = new ArrayList<>();
			for(int nb : graph.neighbors(atom)) {
				if(chainAtom(nb, request)) {
					list.add(nb);
				}
			}
			forest.put(atom, list);
		}
		List<Integer> leaves = new ArrayList<>();
		for(int atom : allowed) {
			if(forest.get(atom).size() <= 1) {
				leaves.add(atom);
			}
		}
		List<Parent> chains = new ArrayList<>();
		for(int i = 0; i < leaves.size(); i++) {
			Map<Integer, Integer> previous = bfs(leaves.get(i), forest);
			for(int j = i; j < leaves.size(); j++) {
				int target = leaves.get(j);
				if(!previous.containsKey(target)) {
					continue;
				}
				List<Integer> path = new ArrayList<>();
				for(int atom = target; atom >= 0; atom = previous.get(atom)) {
					path.add(atom);
				}
				if(request.root >= 0 && !path.contains(request.root)) {
					continue;
				}
				chains.add(new ChainParent(graph, path.stream().mapToInt(Integer::intValue).toArray()));
			}
		}
		return chains;
	}

	private static Map<Integer, Integer> bfs(int start, Map<Integer, List<Integer>> forest) {

		Map<Integer, Integer> previous = new HashMap<>();
		previous.put(start, -1);
		List<Integer> queue = new ArrayList<>();
		queue.add(start);
		for(int i = 0; i < queue.size(); i++) {
			int atom = queue.get(i);
			for(int nb : forest.get(atom)) {
				if(!previous.containsKey(nb)) {
					previous.put(nb, atom);
					queue.add(nb);
				}
			}
		}
		return previous;
	}

	/**
	 * Criteria that depend on the parent hydride only (P-44.1, P-44.2, P-44.3).
	 */
	private int preCompare(Parent a, Parent b, Request request) {

		if(request.principal != null && request.ending == Ending.SUFFIX) {
			int c = Integer.compare(suffixCount(b, request.principal), suffixCount(a, request.principal));
			if(c != 0) {
				return c;
			}
		}
		/*
		 * Silicon is senior to carbon (P-44.1.2): trimethyl(phenoxy)silane.
		 */
		int c = Boolean.compare(b instanceof SilaneParent, a instanceof SilaneParent);
		if(c != 0) {
			return c;
		}
		c = Boolean.compare(b.isRing(), a.isRing());
		if(c != 0) {
			return c;
		}
		if(a.isRing()) {
			c = Boolean.compare(b.count("N") > 0, a.count("N") > 0);
			if(c == 0) {
				c = Boolean.compare(b.heteroatomCount() > 0, a.heteroatomCount() > 0);
			}
			if(c == 0) {
				c = Integer.compare(b.ringCount(), a.ringCount());
			}
			if(c == 0) {
				c = Integer.compare(b.size(), a.size());
			}
			if(c == 0) {
				c = Integer.compare(b.heteroatomCount(), a.heteroatomCount());
			}
			if(c == 0) {
				c = Integer.compare(b.count("O"), a.count("O"));
			}
			if(c == 0) {
				c = Integer.compare(b.count("S"), a.count("S"));
			}
			if(c == 0) {
				c = Integer.compare(b.multipleBondCount(), a.multipleBondCount());
			}
			return c;
		}
		c = Integer.compare(b.size(), a.size());
		if(c == 0) {
			c = Integer.compare(b.multipleBondCount(), a.multipleBondCount());
		}
		if(c == 0) {
			c = Integer.compare(b.doubleBondCount(), a.doubleBondCount());
		}
		return c;
	}

	private int suffixCount(Parent parent, GroupType principal) {

		int count = 0;
		for(Group group : structure.getGroups()) {
			if(group.getType() != principal) {
				continue;
			}
			if(principal.isCarbonIncluded()) {
				int carbon = group.getCarbon();
				if(parent.contains(carbon)) {
					count++;
				} else if(parent.isRing()) {
					for(int nb : graph.neighbors(carbon)) {
						if(parent.contains(nb)) {
							count++;
							break;
						}
					}
				}
			} else {
				for(int anchor : group.getAnchors()) {
					if(parent.contains(anchor)) {
						count++;
						break;
					}
				}
			}
		}
		return count;
	}

	/*
	 * ------------------------------------------------------------------
	 * Analysis of the substituents of a parent
	 * ------------------------------------------------------------------
	 */
	private Analysis analyze(Parent parent, Request request) throws NamingException {

		Analysis analysis = new Analysis();
		BitSet claimed = new BitSet();
		for(int atom : parent.getAtoms()) {
			claimed.set(atom);
		}
		GroupType principal = request.ending == Ending.SUFFIX ? request.principal : null;
		for(int a : parent.getAtoms()) {
			for(int b : graph.neighbors(a)) {
				if(!request.fragment.get(b) || parent.contains(b) || claimed.get(b)) {
					continue;
				}
				Group group = structure.groupOf(b);
				if(principal != null && group != null && group.getType() == principal) {
					if(b != group.getCarbon() && group.isAnchor(a)) {
						addSuffix(group, a, parent, analysis, claimed);
						continue;
					}
					if(b == group.getCarbon() && parent.isRing()) {
						addSuffix(group, a, parent, analysis, claimed);
						continue;
					}
				}
				int order = graph.order(a, b);
				Sub sub = substituent(b, a);
				claim(claimed, graph.branch(b, a));
				analysis.prefixes.add(new Entry(a, sub, b, order));
				if(order == 2) {
					analysis.exocyclicDouble.add(a);
				}
			}
		}
		/*
		 * Check 1: every atom is accounted for by exactly one part of the name.
		 */
		BitSet expected = (BitSet)request.fragment.clone();
		if(!claimed.equals(expected)) {
			throw new NamingException("Atom coverage check failed.");
		}
		return analysis;
	}

	private void claim(BitSet claimed, BitSet atoms) throws NamingException {

		if(claimed.intersects(atoms)) {
			throw new NamingException("Atom coverage check failed (overlap).");
		}
		claimed.or(atoms);
	}

	private void addSuffix(Group group, int anchor, Parent parent, Analysis analysis, BitSet claimed) throws NamingException {

		BitSet atoms = new BitSet();
		for(int atom : group.getAtoms()) {
			atoms.set(atom);
		}
		int carbon = group.getCarbon();
		boolean carbonInParent = carbon >= 0 && parent.contains(carbon);
		if(carbon >= 0 && !carbonInParent) {
			atoms.set(carbon);
		}
		claim(claimed, atoms);
		if(analysis.suffixType != null && analysis.carbonInParent != carbonInParent && group.getType().isCarbonIncluded()) {
			throw new NamingException("Mixed suffix forms are not supported.");
		}
		analysis.suffixType = group.getType();
		analysis.carbonInParent = carbonInParent;
		analysis.suffixAnchors.add(anchor);
		switch(group.getType()) {
			case AMINE:
			case AMINIUM: {
				int nitrogen = group.getNitrogen();
				for(int x : graph.neighbors(nitrogen)) {
					if(x == anchor) {
						continue;
					}
					analysis.nitrogenPrefixes.add(substituent(x, nitrogen));
					claim(claimed, graph.branch(x, nitrogen));
				}
				break;
			}
			case AMIDE: {
				int nitrogen = group.getNitrogen();
				for(int x : graph.neighbors(nitrogen)) {
					if(x == carbon) {
						continue;
					}
					analysis.nitrogenPrefixes.add(substituent(x, nitrogen));
					claim(claimed, graph.branch(x, nitrogen));
				}
				break;
			}
			case ESTER: {
				int oxygen = group.getLinkOxygen();
				for(int x : graph.neighbors(oxygen)) {
					if(x == carbon) {
						continue;
					}
					analysis.esterAlkyls.add(substituent(x, oxygen));
					claim(claimed, graph.branch(x, oxygen));
				}
				break;
			}
			case ACID_HALIDE:
				analysis.halides.add(group.getHalogen());
				break;
			case KETONE:
				analysis.exocyclicDouble.add(anchor);
				analysis.suffixKetones.add(anchor);
				break;
			default:
				break;
		}
	}

	/*
	 * ------------------------------------------------------------------
	 * Numbering criteria (P-31.1.4)
	 * ------------------------------------------------------------------
	 */
	private int compare(Analysis a1, Variant v1, Analysis a2, Variant v2, Request request) {

		int c = Locant.compareLists(v1.heteroLocants, v2.heteroLocants);
		if(c == 0) {
			c = Locant.compareLists(v1.heteroOrderLocants, v2.heteroOrderLocants);
		}
		if(c == 0) {
			c = Locant.compareLists(v1.indicatedHydrogen, v2.indicatedHydrogen);
		}
		if(c == 0) {
			c = Locant.compareLists(suffixLocants(a1, v1, request), suffixLocants(a2, v2, request));
		}
		if(c == 0) {
			c = Integer.compare(v2.keptOxo, v1.keptOxo);
		}
		if(c == 0) {
			c = Boolean.compare(v1.addedHydrogen != null, v2.addedHydrogen != null);
		}
		if(c == 0 && v1.addedHydrogen != null) {
			c = v1.addedHydrogen.compareTo(v2.addedHydrogen);
		}
		if(c == 0) {
			c = Locant.compareLists(v1.unsaturation(), v2.unsaturation());
		}
		if(c == 0) {
			c = Locant.compareLists(v1.enes, v2.enes);
		}
		if(c == 0) {
			c = Integer.compare(a2.prefixes.size(), a1.prefixes.size());
		}
		if(c == 0) {
			c = Locant.compareLists(prefixLocants(a1, v1), prefixLocants(a2, v2));
		}
		if(c == 0) {
			c = Locant.compareLists(Prefixes.citationOrder(items(a1, v1)), Prefixes.citationOrder(items(a2, v2)));
		}
		return c;
	}

	private List<Locant> suffixLocants(Analysis analysis, Variant variant, Request request) {

		List<Locant> locants = new ArrayList<>();
		if(request.ending == Ending.SUFFIX) {
			for(int atom : analysis.suffixAnchors) {
				locants.add(variant.locant(atom));
			}
		} else {
			locants.add(variant.locant(request.ending == Ending.CARBONYL ? request.root : request.root));
		}
		Collections.sort(locants);
		return locants;
	}

	private List<Locant> prefixLocants(Analysis analysis, Variant variant) {

		List<Locant> locants = new ArrayList<>();
		for(Entry entry : analysis.prefixes) {
			locants.add(variant.locant(entry.atom));
		}
		Collections.sort(locants);
		return locants;
	}

	private List<Prefixes.Item> items(Analysis analysis, Variant variant) {

		List<Prefixes.Item> items = new ArrayList<>();
		for(Entry entry : analysis.prefixes) {
			items.add(new Prefixes.Item(variant.locant(entry.atom), entry.sub));
		}
		return items;
	}

	/*
	 * ------------------------------------------------------------------
	 * Substituent prefixes (P-29, P-35, P-6x)
	 * ------------------------------------------------------------------
	 */
	private Sub substituent(int root, int from) throws NamingException {

		long key = ((long)root << 32) | (from & 0xffffffffL);
		Sub sub = cache.get(key);
		if(sub != null) {
			return sub;
		}
		if(++depth > MAX_DEPTH) {
			throw new NamingException("Structure too deeply nested.");
		}
		try {
			sub = computeSubstituent(root, from);
		} finally {
			depth--;
		}
		cache.put(key, sub);
		return sub;
	}

	private Sub computeSubstituent(int b, int a) throws NamingException {

		int order = graph.order(a, b);
		String symbol = graph.symbol(b);
		if(graph.isHalogen(b)) {
			switch(symbol) {
				case "F":
					return Sub.simple("fluoro");
				case "Cl":
					return Sub.simple("chloro");
				case "Br":
					return Sub.simple("bromo");
				default:
					return Sub.simple("iodo");
			}
		}
		if(!structure.isSkeletal(b)) {
			if("O".equals(symbol) || "S".equals(symbol)) {
				boolean oxygen = "O".equals(symbol);
				if(order == 2) {
					return Sub.simple(oxygen ? "oxo" : "sulfanylidene");
				}
				List<Integer> others = others(b, a);
				if(others.isEmpty()) {
					return Sub.simple(oxygen ? "hydroxy" : "sulfanyl");
				}
				int x = others.get(0);
				if(!structure.isSkeletal(x)) {
					throw new NamingException("Unsupported heteroatom chain.");
				}
				Sub r = substituent(x, b);
				return oxygen ? oxy(r) : composite(r, "sulfanyl");
			}
			if("N".equals(symbol)) {
				if(structure.isNitro(b)) {
					return Sub.simple("nitro");
				}
				if(order != 1) {
					throw new NamingException("Unsupported nitrogen substituent.");
				}
				List<Integer> neighbors = others(b, a);
				if(neighbors.size() == 1 && graph.hydrogens(b) == 1) {
					Sub amido = amido(neighbors.get(0), b);
					if(amido != null) {
						return amido;
					}
				}
				List<Sub> subs = new ArrayList<>();
				for(int x : neighbors) {
					subs.add(substituent(x, b));
				}
				String ending = graph.charge(b) == 1 ? "azaniumyl" : "amino";
				if(subs.isEmpty()) {
					return Sub.simple(ending);
				}
				Prefixes.Assembled assembled = Prefixes.unlocated(subs);
				return new Sub(assembled.text + ending, true, assembled.depth);
			}
			throw new NamingException("Unsupported substituent: " + symbol);
		}
		Group group = structure.groupOf(b);
		if(group != null && group.getCarbon() == b) {
			if(!group.contains(a)) {
				return groupCarbonPrefix(group, b);
			}
			return acyl(b, a);
		}
		if(!graph.isRingAtom(b) && hasOxo(b)) {
			List<Integer> others = skeletalOthers(b, a);
			if(others.size() == 1 && graph.isRingAtom(others.get(0))) {
				return ringCarbonyl(b, others.get(0));
			}
		}
		return general(b, a, order);
	}

	private Sub groupCarbonPrefix(Group group, int carbon) throws NamingException {

		switch(group.getType()) {
			case ACID:
				return Sub.simple("carboxy");
			case CARBOXYLATE:
				return Sub.simple("carboxylato");
			case ALDEHYDE:
				return Sub.simple("formyl");
			case NITRILE:
				return Sub.simple("cyano");
			case AMIDE: {
				int nitrogen = group.getNitrogen();
				List<Sub> subs = new ArrayList<>();
				for(int x : others(nitrogen, carbon)) {
					subs.add(substituent(x, nitrogen));
				}
				if(subs.isEmpty()) {
					return Sub.simple("carbamoyl");
				}
				Prefixes.Assembled assembled = Prefixes.unlocated(subs);
				return new Sub(assembled.text + "carbamoyl", true, assembled.depth);
			}
			case ESTER: {
				int oxygen = group.getLinkOxygen();
				int x = others(oxygen, carbon).get(0);
				Sub alkoxy = oxy(substituent(x, oxygen));
				if(alkoxy.isCompound()) {
					return new Sub(alkoxy.enclosed() + "carbonyl", true, alkoxy.getDepth() + 1);
				}
				return new Sub(alkoxy.getName() + "carbonyl", true, 0);
			}
			case ACID_HALIDE: {
				Sub halogen = computeSubstituent(group.getHalogen(), carbon);
				return new Sub(halogen.getName() + "carbonyl", true, 0);
			}
			default:
				throw new NamingException("Unexpected group carbon.");
		}
	}

	/**
	 * Acyl group R-C(=O)- named from the heteroatom side (e.g. acetyl in acetyloxy).
	 */
	private Sub acyl(int carbon, int from) throws NamingException {

		List<Integer> others = skeletalOthers(carbon, from);
		if(others.isEmpty()) {
			return Sub.simple("formyl");
		}
		if(graph.isRingAtom(others.get(0))) {
			return ringCarbonyl(carbon, others.get(0));
		}
		return general(carbon, from, 1);
	}

	/**
	 * Acylamino groups R-CO-NH- are named as amido prefixes (P-66.1.1.4.4): acetamido,
	 * 2-aminopropanamido, benzamido, pyrrolidine-2-carboxamido. Null if not an acyl group.
	 */
	private Sub amido(int carbon, int nitrogen) throws NamingException {

		Group group = structure.groupOf(carbon);
		if(group == null || group.getType() != GroupType.AMIDE || group.getCarbon() != carbon || !group.contains(nitrogen)) {
			return null;
		}
		List<Integer> others = skeletalOthers(carbon, nitrogen);
		if(others.isEmpty()) {
			return Sub.simple("formamido");
		}
		int next = others.get(0);
		if(graph.isRingAtom(next)) {
			return ringCarbonyl(carbon, next, Ending.AMIDO);
		}
		BitSet fragment = graph.branch(carbon, nitrogen);
		Request request = new Request(fragment, carbon, 1, null, Ending.AMIDO);
		NamingException last = null;
		for(Evaluation evaluation : evaluate(request, 1)) {
			try {
				return renderSubstituent(evaluation, evaluation.ranked.get(0), request);
			} catch(NamingException e) {
				last = e;
			}
		}
		throw last != null ? last : new NamingException("Amido group could not be named.");
	}

	/**
	 * Ring-C(=O)- e.g. benzoyl, cyclohexanecarbonyl, pyridine-3-carbonyl.
	 */
	private Sub ringCarbonyl(int carbon, int ringAtom) throws NamingException {

		return ringCarbonyl(carbon, ringAtom, Ending.CARBONYL);
	}

	private Sub ringCarbonyl(int carbon, int ringAtom, Ending ending) throws NamingException {

		BitSet fragment = graph.branch(ringAtom, carbon);
		Request request = new Request(fragment, ringAtom, 1, null, ending);
		Evaluation evaluation = evaluate(request, 1).get(0);
		return renderSubstituent(evaluation, evaluation.ranked.get(0), request);
	}

	private Sub general(int root, int from, int order) throws NamingException {

		BitSet fragment = graph.branch(root, from);
		Request request = new Request(fragment, root, order, null, Ending.YL);
		NamingException last = null;
		for(Evaluation evaluation : evaluate(request, 1)) {
			try {
				return renderSubstituent(evaluation, evaluation.ranked.get(0), request);
			} catch(NamingException e) {
				last = e;
			}
		}
		throw last != null ? last : new NamingException("Substituent could not be named.");
	}

	private Sub oxy(Sub r) {

		if(!r.isCompound()) {
			switch(r.getName()) {
				case "methyl":
					return Sub.simple("methoxy");
				case "ethyl":
					return Sub.simple("ethoxy");
				case "propyl":
					return Sub.simple("propoxy");
				case "butyl":
					return Sub.simple("butoxy");
				case "phenyl":
					return Sub.simple("phenoxy");
				case "tert-butyl":
					return Sub.simple("tert-butoxy");
				default:
					break;
			}
		}
		/*
		 * The contracted forms methoxy, ethoxy, propoxy, butoxy and phenoxy may be substituted
		 * (P-63.2.2.2): 2-methylpropoxy, (acetyloxy)methoxy, 4-chlorophenoxy.
		 */
		Matcher matcher = CONTRACTED_OXY.matcher(r.getName());
		if(matcher.matches() && !matcher.group(1).endsWith("cyclo")) {
			return new Sub(matcher.group(1) + matcher.group(2) + "oxy", r.isCompound(), r.getDepth());
		}
		return composite(r, "oxy");
	}

	private Sub composite(Sub r, String ending) {

		if(r.isCompound()) {
			return new Sub(r.enclosed() + ending, true, r.getDepth() + 1);
		}
		return new Sub(r.getName() + ending, true, r.getDepth());
	}

	private List<Integer> others(int atom, int exclude) {

		List<Integer> list = new ArrayList<>();
		for(int nb : graph.neighbors(atom)) {
			if(nb != exclude) {
				list.add(nb);
			}
		}
		return list;
	}

	private List<Integer> skeletalOthers(int atom, int exclude) {

		List<Integer> list = new ArrayList<>();
		for(int nb : graph.neighbors(atom)) {
			if(nb != exclude && structure.isSkeletal(nb)) {
				list.add(nb);
			}
		}
		return list;
	}

	private boolean hasOxo(int atom) {

		for(int nb : graph.neighbors(atom)) {
			if(graph.is(nb, "O") && graph.order(atom, nb) == 2 && !graph.isRingAtom(nb)) {
				return true;
			}
		}
		return false;
	}

	/*
	 * ------------------------------------------------------------------
	 * Rendering
	 * ------------------------------------------------------------------
	 */
	private boolean omitLocants(Parent parent, Variant variant, int features) {

		if(parent.size() == 1) {
			return true;
		}
		if(!parent.isHomogeneous()) {
			return false;
		}
		int multiple = variant.enes.size() + variant.ynes.size();
		if(parent instanceof ChainParent && parent.size() == 2) {
			multiple = 0;
		}
		if(features == 0) {
			return multiple <= 1;
		}
		return features == 1 && multiple == 0;
	}

	private String descriptors(Parent parent, Analysis analysis, Variant variant, boolean omit) {

		List<Object[]> list = new ArrayList<>();
		for(int atom : parent.getAtoms()) {
			int index = stereo.tetrahedral(atom);
			if(index >= 0) {
				list.add(new Object[]{variant.locant(atom), index});
			}
			for(int nb : graph.neighbors(atom)) {
				if(atom < nb && parent.contains(nb)) {
					int db = stereo.doubleBond(atom, nb);
					if(db >= 0) {
						Locant a = variant.locant(atom);
						Locant b = variant.locant(nb);
						list.add(new Object[]{a.compareTo(b) < 0 ? a : b, db});
					}
				}
			}
		}
		for(Entry entry : analysis.prefixes) {
			if(entry.order == 2) {
				int db = stereo.doubleBond(entry.atom, entry.root);
				if(db >= 0) {
					list.add(new Object[]{variant.locant(entry.atom), db});
				}
			}
		}
		if(list.isEmpty()) {
			return "";
		}
		list.sort(Comparator.comparing(o -> (Locant)o[0]));
		StringBuilder builder = new StringBuilder("(");
		for(int i = 0; i < list.size(); i++) {
			if(i > 0) {
				builder.append(",");
			}
			if(!omit) {
				builder.append(list.get(i)[0]);
			}
			builder.append(Stereo.mark((Integer)list.get(i)[1]));
		}
		builder.append(")-");
		return builder.toString();
	}

	private String renderWhole(Evaluation evaluation, Variant variant) throws NamingException {

		Parent parent = evaluation.parent;
		Analysis analysis = evaluation.analysis;
		GroupType type = analysis.suffixType;
		List<Prefixes.Item> items = items(analysis, variant);
		int features = analysis.prefixes.size();
		boolean chainSuffix = type != null && type.isCarbonIncluded() && analysis.carbonInParent;
		if(type != null && !chainSuffix) {
			features += analysis.suffixAnchors.size();
		}
		boolean omit = omitLocants(parent, variant, features);
		String retained = retainedName(parent, analysis);
		if(retained != null && parent instanceof ChainParent) {
			omit = true;
		}
		if(!analysis.nitrogenPrefixes.isEmpty()) {
			if(analysis.suffixAnchors.size() > 1) {
				throw new NamingException("N-substitution of several suffix groups is not supported.");
			}
			for(Sub sub : analysis.nitrogenPrefixes) {
				items.add(new Prefixes.Item(Locant.N, sub));
			}
		}
		Prefixes.Assembled prefixes = assemble(parent, items, omit);
		String body;
		if(retained != null) {
			body = retained;
		} else {
			String core = parent.core(variant, omit);
			if(parent instanceof BiphenylParent && type != null) {
				core = "[" + core + "]";
			}
			body = type == null ? core : attachSuffix(core, analysis, variant, omit, chainSuffix);
			body = Prefixes.concat(parent.hydroPrefix(variant), body);
		}
		String name = Prefixes.concat(prefixes.text, body);
		name = descriptors(parent, analysis, variant, omit) + name;
		if(type == GroupType.ESTER) {
			List<Prefixes.Item> alkyls = new ArrayList<>();
			for(Sub sub : analysis.esterAlkyls) {
				alkyls.add(new Prefixes.Item(Locant.of(1), sub));
			}
			StringBuilder builder = new StringBuilder();
			for(List<Prefixes.Item> group : Prefixes.groups(alkyls)) {
				Sub sub = group.get(0).getSub();
				if(builder.length() > 0) {
					builder.append(" ");
				}
				if(group.size() > 1) {
					builder.append(sub.isCompound() ? Numerals.complexMultiplier(group.size()) + sub.enclosed() : Numerals.multiplier(group.size()) + sub.getName());
				} else {
					builder.append(sub.getName());
				}
			}
			name = builder + " " + name;
		} else if(type == GroupType.ACID_HALIDE) {
			Set<String> symbols = new HashSet<>();
			for(int halogen : analysis.halides) {
				symbols.add(graph.symbol(halogen));
			}
			if(symbols.size() != 1) {
				throw new NamingException("Mixed acid halides are not supported.");
			}
			String halide = switch(symbols.iterator().next()) {
				case "F" -> "fluoride";
				case "Cl" -> "chloride";
				case "Br" -> "bromide";
				default -> "iodide";
			};
			name = name + " " + Numerals.multiplier(analysis.halides.size()) + halide;
		}
		return name;
	}

	/**
	 * Prefixes of a mononuclear parent need no locants and are separated by enclosing marks,
	 * e.g. trimethyl(phenoxy)silane (P-16.5.1.2).
	 */
	private static Prefixes.Assembled assemble(Parent parent, List<Prefixes.Item> items, boolean omit) throws NamingException {

		if(parent instanceof SilaneParent) {
			List<Sub> subs = new ArrayList<>();
			for(Prefixes.Item item : items) {
				subs.add(item.getSub());
			}
			return Prefixes.unlocated(subs);
		}
		return Prefixes.assemble(items, omit);
	}

	private String retainedName(Parent parent, Analysis analysis) {

		GroupType type = analysis.suffixType;
		if(type == null || analysis.suffixAnchors.size() != 1) {
			return null;
		}
		if(parent.isBenzene()) {
			return switch(type) {
				case ALCOHOL -> "phenol";
				case AMINE -> "aniline";
				case ACID -> "benzoic acid";
				case ESTER, CARBOXYLATE -> "benzoate";
				case ACID_HALIDE -> "benzoyl";
				case AMIDE -> "benzamide";
				case NITRILE -> "benzonitrile";
				case ALDEHYDE -> "benzaldehyde";
				default -> null;
			};
		}
		if(parent instanceof ChainParent && type.isCarbonIncluded() && analysis.carbonInParent && parent.multipleBondCount() == 0) {
			if(parent.size() == 1) {
				return switch(type) {
					case ACID -> "formic acid";
					case ESTER, CARBOXYLATE -> "formate";
					case AMIDE -> "formamide";
					case ALDEHYDE -> "formaldehyde";
					default -> null;
				};
			}
			if(parent.size() == 2) {
				return switch(type) {
					case ACID -> "acetic acid";
					case ESTER, CARBOXYLATE -> "acetate";
					case AMIDE -> "acetamide";
					case NITRILE -> "acetonitrile";
					case ALDEHYDE -> "acetaldehyde";
					case ACID_HALIDE -> "acetyl";
					default -> null;
				};
			}
		}
		return null;
	}

	private String attachSuffix(String core, Analysis analysis, Variant variant, boolean omit, boolean chainSuffix) throws NamingException {

		GroupType type = analysis.suffixType;
		int count = analysis.suffixAnchors.size();
		String multiplier = Numerals.multiplier(count);
		if(chainSuffix) {
			return elide(core, Numerals.joinSuffix(multiplier, type.getChainSuffix()));
		}
		List<Locant> locants = new ArrayList<>();
		for(int atom : analysis.suffixAnchors) {
			locants.add(variant.locant(atom));
		}
		Collections.sort(locants);
		String word = Numerals.joinSuffix(multiplier, type.isCarbonIncluded() ? type.getRingSuffix() : type.getChainSuffix());
		if(omit && variant.addedHydrogen == null) {
			return elide(core, word);
		}
		StringBuilder text = new StringBuilder();
		for(int i = 0; i < locants.size(); i++) {
			if(i > 0) {
				text.append(",");
			}
			text.append(locants.get(i));
		}
		if(variant.addedHydrogen != null) {
			text.append("(").append(variant.addedHydrogen).append("H)");
		}
		return elideBeforeLocant(core, word) + "-" + text + "-" + word;
	}

	private static boolean vowel(char c) {

		return "aeiouy".indexOf(c) >= 0;
	}

	private static String elide(String core, String word) {

		if(core.endsWith("e") && !word.isEmpty() && vowel(word.charAt(0))) {
			return core.substring(0, core.length() - 1) + word;
		}
		return core + word;
	}

	private static String elideBeforeLocant(String core, String word) {

		if(core.endsWith("e") && !word.isEmpty() && vowel(word.charAt(0))) {
			return core.substring(0, core.length() - 1);
		}
		return core;
	}

	private Sub renderSubstituent(Evaluation evaluation, Variant variant, Request request) throws NamingException {

		Parent parent = evaluation.parent;
		Analysis analysis = evaluation.analysis;
		Locant free = variant.locant(request.root);
		List<Entry> entries = new ArrayList<>(analysis.prefixes);
		boolean acyl = false;
		boolean amidoChain = request.ending == Ending.AMIDO && parent instanceof ChainParent;
		if((request.ending == Ending.YL || amidoChain) && parent instanceof ChainParent && free.equals(Locant.of(1)) && request.order == 1) {
			for(Entry entry : entries) {
				if(entry.atom == request.root && "oxo".equals(entry.sub.getName())) {
					entries.remove(entry);
					acyl = true;
					break;
				}
			}
		}
		List<Prefixes.Item> items = new ArrayList<>();
		for(Entry entry : entries) {
			items.add(new Prefixes.Item(variant.locant(entry.atom), entry.sub));
		}
		int features = entries.size() + (acyl ? 0 : 1);
		boolean omit = omitLocants(parent, variant, features);
		if(acyl && amidoChain) {
			omit = parent.size() <= 2 ? entries.isEmpty() : omit;
		} else if(acyl) {
			omit = omit || parent.size() <= 2 && entries.isEmpty();
		}
		Prefixes.Assembled prefixes = assemble(parent, items, omit);
		String core = parent.core(variant, omit);
		String body;
		if(acyl && amidoChain) {
			body = elide(core, "amido");
			if("ethanamido".equals(body)) {
				body = "acetamido";
			}
		} else if(amidoChain) {
			throw new NamingException("Amido group expected.");
		} else if(acyl) {
			body = elide(core, "oyl");
			if("ethanoyl".equals(body)) {
				body = "acetyl";
			}
		} else if(request.ending == Ending.AMIDO) {
			if(parent.isBenzene()) {
				body = "benzamido";
			} else if(omit) {
				body = core + "carboxamido";
			} else {
				body = core + "-" + free + "-carboxamido";
			}
		} else if(request.ending == Ending.CARBONYL) {
			if(parent.isBenzene()) {
				body = "benzoyl";
			} else if(omit) {
				body = core + "carbonyl";
			} else {
				body = core + "-" + free + "-carbonyl";
			}
		} else {
			String word = request.order == 1 ? "yl" : request.order == 2 ? "ylidene" : "ylidyne";
			if(parent.isBenzene() && request.order == 1) {
				body = "phenyl";
			} else if(parent instanceof SilaneParent && request.order == 1) {
				body = "silyl";
			} else if(parent.isSaturatedHydrocarbon() && (parent.isRing() || free.equals(Locant.of(1)))) {
				body = (parent.isRing() ? "cyclo" : "") + Numerals.alkaneStem(parent.size()) + word;
			} else if(omit) {
				body = elide(core, word);
			} else {
				body = elideBeforeLocant(core, word) + "-" + free + "-" + word;
			}
		}
		body = Prefixes.concat(parent.hydroPrefix(variant), body);
		String name = Prefixes.concat(prefixes.text, body);
		boolean retained = false;
		if("phenylmethyl".equals(name)) {
			name = "benzyl";
			retained = true;
		} else if("2-methylpropan-2-yl".equals(name)) {
			name = "tert-butyl";
			retained = true;
		}
		String stereoDescriptors = descriptors(parent, analysis, variant, omit);
		name = stereoDescriptors + name;
		boolean simple = (items.isEmpty() || retained) && stereoDescriptors.isEmpty() && !name.matches(".*[0-9].*");
		int depthInside = Math.max(prefixes.depth, stereoDescriptors.isEmpty() ? 0 : 1);
		return new Sub(name, !simple, depthInside);
	}
}