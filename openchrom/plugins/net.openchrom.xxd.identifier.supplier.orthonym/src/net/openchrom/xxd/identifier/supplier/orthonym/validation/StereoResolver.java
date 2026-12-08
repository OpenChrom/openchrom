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
package net.openchrom.xxd.identifier.supplier.orthonym.validation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.openchrom.xxd.identifier.supplier.orthonym.assembly.Stereo;

/**
 * Resolves the stereodescriptor placeholders of a candidate name. Instead of a CIP labeller,
 * the descriptors are chosen such that the structure OPSIN reads from the name has the same
 * stereo layers in its InChI as the input. The final name is always verified as a whole.
 */
public final class StereoResolver {

	private static final Pattern MARK = Pattern.compile(Stereo.MARK + "([0-9]+)" + Stereo.MARK);
	private static final int MAX_PASSES = 4;
	private static final int MAX_BRUTE_FORCE = 8;
	private static final int MISMATCH = Integer.MAX_VALUE;
	//
	private final RoundTrip roundTrip;

	public StereoResolver(RoundTrip roundTrip) {

		this.roundTrip = roundTrip;
	}

	/**
	 * Returns the verified name or null.
	 */
	public String resolve(String template, Stereo stereo, String targetInchi) {

		int size = stereo.size();
		Matcher matcher = MARK.matcher(template);
		Map<Integer, Integer> occurrences = new HashMap<>();
		while(matcher.find()) {
			occurrences.merge(Integer.parseInt(matcher.group(1)), 1, Integer::sum);
		}
		for(int i = 0; i < size; i++) {
			if(occurrences.getOrDefault(i, 0) != 1) {
				return null;
			}
		}
		if(occurrences.size() != size) {
			return null;
		}
		boolean[] flip = new boolean[size];
		String name = apply(template, stereo, flip);
		int distance = distance(roundTrip.readBack(name), targetInchi);
		if(distance == MISMATCH) {
			return null;
		}
		for(int pass = 0; pass < MAX_PASSES && distance > 0; pass++) {
			boolean improved = false;
			for(int i = 0; i < size && distance > 0; i++) {
				flip[i] = !flip[i];
				int d = distance(roundTrip.readBack(apply(template, stereo, flip)), targetInchi);
				if(d < distance) {
					distance = d;
					improved = true;
				} else {
					flip[i] = !flip[i];
				}
			}
			if(!improved) {
				break;
			}
		}
		if(distance == 0) {
			return apply(template, stereo, flip);
		}
		if(size <= MAX_BRUTE_FORCE) {
			for(int mask = 0; mask < (1 << size); mask++) {
				for(int i = 0; i < size; i++) {
					flip[i] = (mask & (1 << i)) != 0;
				}
				String candidate = apply(template, stereo, flip);
				if(targetInchi.equals(roundTrip.readBack(candidate))) {
					return candidate;
				}
			}
		}
		return null;
	}

	private static String apply(String template, Stereo stereo, boolean[] flip) {

		Matcher matcher = MARK.matcher(template);
		StringBuilder builder = new StringBuilder();
		while(matcher.find()) {
			int index = Integer.parseInt(matcher.group(1));
			String descriptor;
			if(stereo.isTetrahedral(index)) {
				descriptor = flip[index] ? "S" : "R";
			} else {
				descriptor = flip[index] ? "Z" : "E";
			}
			matcher.appendReplacement(builder, descriptor);
		}
		matcher.appendTail(builder);
		return builder.toString();
	}

	/**
	 * Number of differing stereo parities or MISMATCH if the constitution differs.
	 */
	static int distance(String inchi, String target) {

		if(inchi == null || target == null) {
			return MISMATCH;
		}
		if(inchi.equals(target)) {
			return 0;
		}
		Layers a = new Layers(inchi);
		Layers b = new Layers(target);
		if(!a.base.toString().equals(b.base.toString())) {
			return MISMATCH;
		}
		Set<String> keys = new HashSet<>(a.parities.keySet());
		keys.addAll(b.parities.keySet());
		int distance = 0;
		for(String key : keys) {
			Character pa = a.parities.get(key);
			Character pb = b.parities.get(key);
			if(pa == null || !pa.equals(pb)) {
				distance++;
			}
		}
		return distance == 0 ? 1 : distance;
	}

	private static final class Layers {

		private final StringBuilder base = new StringBuilder();
		private final Map<String, Character> parities = new HashMap<>();

		Layers(String inchi) {

			String[] parts = inchi.split("/");
			String tetrahedral = null;
			boolean inverted = false;
			for(String part : parts) {
				if(part.isEmpty()) {
					continue;
				}
				char c = part.charAt(0);
				if(c == 't') {
					tetrahedral = part.substring(1);
				} else if(c == 'm') {
					inverted = part.startsWith("m1");
				} else if(c == 'b') {
					for(String entry : part.substring(1).split(",")) {
						if(entry.length() > 1) {
							parities.put("b" + entry.substring(0, entry.length() - 1), entry.charAt(entry.length() - 1));
						}
					}
				} else if(c != 's') {
					base.append("/").append(part);
				}
			}
			if(tetrahedral != null) {
				for(String entry : tetrahedral.split(",")) {
					if(entry.length() > 1) {
						char parity = entry.charAt(entry.length() - 1);
						if(inverted && (parity == '+' || parity == '-')) {
							parity = parity == '+' ? '-' : '+';
						}
						parities.put("t" + entry.substring(0, entry.length() - 1), parity);
					}
				}
			}
		}
	}
}