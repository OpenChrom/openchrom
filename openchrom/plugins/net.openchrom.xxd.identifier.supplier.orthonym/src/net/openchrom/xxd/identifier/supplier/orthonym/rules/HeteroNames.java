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
import java.util.TreeMap;

import net.openchrom.xxd.identifier.supplier.orthonym.perception.NamingException;

/**
 * Names of heteromonocycles: retained names (P-22.2.1) and the extended Hantzsch-Widman
 * system (P-22.2.2), plus the replacement prefixes 'oxa', 'thia', 'aza' (P-15.4).
 */
public final class HeteroNames {

	/*
	 * Seniority of heteroatoms in replacement and Hantzsch-Widman prefixes: O > S > N.
	 */
	public static final String[] SENIORITY = {"O", "S", "N"};
	private static final Map<String, String> PREFIX = Map.of("O", "oxa", "S", "thia", "N", "aza");
	private static final Map<String, String> RETAINED_MANCUDE = new HashMap<>();
	private static final Map<String, String> RETAINED_SATURATED = new HashMap<>();
	static {
		RETAINED_MANCUDE.put("5:1N", "pyrrole");
		RETAINED_MANCUDE.put("5:1O", "furan");
		RETAINED_MANCUDE.put("5:1S", "thiophene");
		RETAINED_MANCUDE.put("5:1N,3N", "imidazole");
		RETAINED_MANCUDE.put("5:1N,2N", "pyrazole");
		RETAINED_MANCUDE.put("6:1N", "pyridine");
		RETAINED_MANCUDE.put("6:1N,2N", "pyridazine");
		RETAINED_MANCUDE.put("6:1N,3N", "pyrimidine");
		RETAINED_MANCUDE.put("6:1N,4N", "pyrazine");
		RETAINED_MANCUDE.put("6:1O", "pyran");
		RETAINED_MANCUDE.put("6:1S", "thiopyran");
		RETAINED_SATURATED.put("5:1N", "pyrrolidine");
		RETAINED_SATURATED.put("6:1N", "piperidine");
		RETAINED_SATURATED.put("6:1N,4N", "piperazine");
		RETAINED_SATURATED.put("6:1O,4N", "morpholine");
		RETAINED_SATURATED.put("6:1S,4N", "thiomorpholine");
		RETAINED_SATURATED.put("5:1N,3N", "imidazolidine");
		RETAINED_SATURATED.put("5:1N,2N", "pyrazolidine");
	}

	private HeteroNames() {

	}

	public static int seniority(String symbol) {

		for(int i = 0; i < SENIORITY.length; i++) {
			if(SENIORITY[i].equals(symbol)) {
				return i;
			}
		}
		return SENIORITY.length;
	}

	/**
	 * Name of a heteromonocycle.
	 *
	 * @param heteroatoms
	 *            locant to element symbol (all heteroatoms of the ring)
	 */
	public static String monocycle(int size, TreeMap<Locant, String> heteroatoms, boolean saturated) throws NamingException {

		StringBuilder key = new StringBuilder();
		key.append(size).append(":");
		boolean first = true;
		for(Map.Entry<Locant, String> entry : heteroatoms.entrySet()) {
			if(!first) {
				key.append(",");
			}
			key.append(entry.getKey()).append(entry.getValue());
			first = false;
		}
		String retained = saturated ? RETAINED_SATURATED.get(key.toString()) : RETAINED_MANCUDE.get(key.toString());
		if(retained != null) {
			return retained;
		}
		if(size < 3 || size > 10) {
			throw new NamingException("Heteromonocycle size not supported: " + size);
		}
		String prefixes = prefixes(heteroatoms);
		String last = null;
		boolean nitrogen = heteroatoms.containsValue("N");
		for(String symbol : SENIORITY) {
			if(heteroatoms.containsValue(symbol)) {
				last = symbol;
			}
		}
		String stem = stem(size, saturated, nitrogen, last);
		String name = elide(prefixes, stem);
		if(heteroatoms.size() > 1) {
			name = Parent.join(new ArrayList<>(heteroatoms.keySet())) + "-" + name;
		}
		return name;
	}

	/**
	 * Replacement or Hantzsch-Widman prefixes without locants, e.g. 'dioxa', 'oxaza'.
	 */
	public static String prefixes(Map<Locant, String> heteroatoms) throws NamingException {

		StringBuilder builder = new StringBuilder();
		for(String symbol : SENIORITY) {
			int count = 0;
			for(String value : heteroatoms.values()) {
				if(value.equals(symbol)) {
					count++;
				}
			}
			if(count > 0) {
				String part = elide(Numerals.multiplier(count), PREFIX.get(symbol));
				builder.replace(0, builder.length(), elide(builder.toString(), part));
			}
		}
		return builder.toString();
	}

	/**
	 * Replacement prefixes with locants, e.g. '2-oxa-5-aza' for von Baeyer and spiro names.
	 */
	public static String replacement(Map<Locant, String> heteroatoms) throws NamingException {

		List<String> parts = new ArrayList<>();
		for(String symbol : SENIORITY) {
			List<Locant> locants = new ArrayList<>();
			for(Map.Entry<Locant, String> entry : heteroatoms.entrySet()) {
				if(entry.getValue().equals(symbol)) {
					locants.add(entry.getKey());
				}
			}
			if(!locants.isEmpty()) {
				java.util.Collections.sort(locants);
				parts.add(Parent.join(locants) + "-" + Numerals.multiplier(locants.size()) + PREFIX.get(symbol));
			}
		}
		return String.join("-", parts);
	}

	private static String stem(int size, boolean saturated, boolean nitrogen, String last) {

		switch(size) {
			case 3:
				return saturated ? (nitrogen ? "iridine" : "irane") : (nitrogen ? "irine" : "irene");
			case 4:
				return saturated ? (nitrogen ? "etidine" : "etane") : "ete";
			case 5:
				return saturated ? (nitrogen ? "olidine" : "olane") : "ole";
			case 6:
				if("N".equals(last)) {
					return saturated ? "inane" : "ine";
				}
				return saturated ? "ane" : "ine";
			case 7:
				return saturated ? "epane" : "epine";
			case 8:
				return saturated ? "ocane" : "ocine";
			case 9:
				return saturated ? "onane" : "onine";
			default:
				return saturated ? "ecane" : "ecine";
		}
	}

	/**
	 * Elision of a terminal 'a' before a vowel (P-16.7).
	 */
	public static String elide(String prefix, String next) {

		if(prefix.isEmpty()) {
			return next;
		}
		if(prefix.endsWith("a") && !next.isEmpty() && "aeiouy".indexOf(next.charAt(0)) >= 0) {
			return prefix.substring(0, prefix.length() - 1) + next;
		}
		return prefix + next;
	}
}