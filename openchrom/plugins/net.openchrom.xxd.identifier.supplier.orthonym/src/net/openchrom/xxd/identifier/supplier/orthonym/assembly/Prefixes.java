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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.openchrom.xxd.identifier.supplier.orthonym.perception.NamingException;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.Locant;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.Numerals;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.Parent;

/**
 * Assembly of detachable prefixes: multiplication (di, bis), alphanumerical order and enclosing marks.
 */
public final class Prefixes {

	private Prefixes() {

	}

	public static final class Item {

		private final Locant locant;
		private final Sub sub;

		public Item(Locant locant, Sub sub) {

			this.locant = locant;
			this.sub = sub;
		}

		public Locant getLocant() {

			return locant;
		}

		public Sub getSub() {

			return sub;
		}
	}

	public static final class Assembled {

		public final String text;
		public final int depth;

		Assembled(String text, int depth) {

			this.text = text;
			this.depth = depth;
		}
	}

	/**
	 * Groups the prefixes by name and sorts the groups alphanumerically.
	 */
	public static List<List<Item>> groups(List<Item> items) {

		Map<String, List<Item>> map = new LinkedHashMap<>();
		for(Item item : items) {
			map.computeIfAbsent(item.sub.getName(), _ -> new ArrayList<>()).add(item);
		}
		List<List<Item>> groups = new ArrayList<>(map.values());
		for(List<Item> group : groups) {
			group.sort((a, b) -> a.locant.compareTo(b.locant));
		}
		groups.sort((a, b) -> {
			Sub sa = a.get(0).sub;
			Sub sb = b.get(0).sub;
			int c = sa.sortKey().compareTo(sb.sortKey());
			if(c != 0) {
				return c;
			}
			return sa.getName().compareTo(sb.getName());
		});
		return groups;
	}

	/**
	 * Locants in order of citation, used for the last numbering criterion (P-31.1.4.3.5).
	 */
	public static List<Locant> citationOrder(List<Item> items) {

		List<Locant> locants = new ArrayList<>();
		for(List<Item> group : groups(items)) {
			for(Item item : group) {
				if(!item.locant.isNitrogen()) {
					locants.add(item.locant);
				}
			}
		}
		return locants;
	}

	/**
	 * Builds e.g. '2,3-dichloro-N-methyl-4-(propan-2-yl)'.
	 *
	 * @param omitNumericLocants
	 *            omit numeric locants (e.g. chloromethane, 'N' locants are kept)
	 */
	public static Assembled assemble(List<Item> items, boolean omitNumericLocants) throws NamingException {

		StringBuilder builder = new StringBuilder();
		int depth = 0;
		for(List<Item> group : groups(items)) {
			Sub sub = group.get(0).sub;
			List<Locant> locants = new ArrayList<>();
			boolean cite = false;
			for(Item item : group) {
				locants.add(item.locant);
				if(item.locant.isNitrogen() || !omitNumericLocants) {
					cite = true;
				}
			}
			Collections.sort(locants);
			StringBuilder part = new StringBuilder();
			if(cite) {
				part.append(Parent.join(locants)).append("-");
			}
			int count = group.size();
			if(sub.isCompound()) {
				part.append(Numerals.complexMultiplier(count)).append(sub.enclosed());
				depth = Math.max(depth, sub.getDepth() + 1);
			} else {
				part.append(Numerals.multiplier(count)).append(sub.getName());
				depth = Math.max(depth, sub.getDepth());
			}
			if(builder.length() > 0 && startsWithLocant(part.toString())) {
				builder.append("-");
			}
			builder.append(part);
		}
		return new Assembled(builder.toString(), depth);
	}

	/**
	 * Builds prefixes without locants, e.g. 'dimethyl' or 'ethyl(methyl)' for amino, carbamoyl ...
	 */
	public static Assembled unlocated(List<Sub> subs) throws NamingException {

		List<Item> items = new ArrayList<>();
		for(Sub sub : subs) {
			items.add(new Item(Locant.of(1), sub));
		}
		StringBuilder builder = new StringBuilder();
		int depth = 0;
		int index = 0;
		for(List<Item> group : groups(items)) {
			Sub sub = group.get(0).sub;
			int count = group.size();
			String text;
			if(sub.isCompound()) {
				text = Numerals.complexMultiplier(count) + sub.enclosed();
				depth = Math.max(depth, sub.getDepth() + 1);
			} else {
				text = Numerals.multiplier(count) + sub.getName();
				if(index > 0) {
					text = "(" + text + ")";
					depth = Math.max(depth, 1);
				}
			}
			builder.append(text);
			index++;
		}
		return new Assembled(builder.toString(), depth);
	}

	public static boolean startsWithLocant(String text) {

		return !text.isEmpty() && (Character.isDigit(text.charAt(0)) || text.startsWith("N,") || text.startsWith("N-") || text.charAt(0) == '(' && text.length() > 1 && Character.isDigit(text.charAt(1)));
	}

	/**
	 * Joins two name parts with a hyphen if the second part starts with a locant.
	 */
	public static String concat(String first, String second) {

		if(first.isEmpty()) {
			return second;
		}
		if(second.isEmpty()) {
			return first;
		}
		if(Character.isDigit(second.charAt(0)) || second.startsWith("N-") || second.startsWith("N,")) {
			return first + "-" + second;
		}
		return first + second;
	}
}