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

import java.util.List;
import java.util.Objects;

/**
 * A locant such as 1, 4a or N. A compound locant (e.g. 1(6)) carries a secondary locant.
 * Ordering follows the 'first point of difference' rule (P-14.3.5): N is lower than numerals,
 * 4 is lower than 4a and 4a is lower than 5.
 */
public final class Locant implements Comparable<Locant> {

	public static final Locant N = new Locant(-1, (char)0, null);
	//
	private final int number;
	private final char letter;
	private final int primes;
	private final Locant secondary;

	private Locant(int number, char letter, Locant secondary) {

		this(number, letter, 0, secondary);
	}

	private Locant(int number, char letter, int primes, Locant secondary) {

		this.number = number;
		this.letter = letter;
		this.primes = primes;
		this.secondary = secondary;
	}

	public static Locant primed(int number, int primes) {

		return new Locant(number, (char)0, primes, null);
	}

	public static Locant of(int number) {

		return new Locant(number, (char)0, null);
	}

	public static Locant of(int number, char letter) {

		return new Locant(number, letter, null);
	}

	/**
	 * Parses locants like "1", "4a", "N".
	 */
	public static Locant parse(String text) {

		if("N".equals(text)) {
			return N;
		}
		int i = 0;
		while(i < text.length() && Character.isDigit(text.charAt(i))) {
			i++;
		}
		int number = Integer.parseInt(text.substring(0, i));
		char letter = i < text.length() && text.charAt(i) != '\'' ? text.charAt(i) : (char)0;
		int primes = (int)text.chars().filter(ch -> ch == '\'').count();
		return new Locant(number, letter, primes, null);
	}

	public Locant withSecondary(Locant other) {

		return new Locant(number, letter, primes, other);
	}

	public boolean isNitrogen() {

		return number < 0;
	}

	public int getNumber() {

		return number;
	}

	public boolean hasLetter() {

		return letter != 0;
	}

	@Override
	public int compareTo(Locant o) {

		int c = Integer.compare(number, o.number);
		if(c != 0) {
			return c;
		}
		c = Character.compare(letter, o.letter);
		if(c != 0) {
			return c;
		}
		c = Integer.compare(primes, o.primes);
		if(c != 0) {
			return c;
		}
		if(secondary == null && o.secondary == null) {
			return 0;
		}
		if(secondary == null) {
			return -1;
		}
		if(o.secondary == null) {
			return 1;
		}
		return secondary.compareTo(o.secondary);
	}

	/**
	 * Compares two (sorted) locant lists by the first point of difference.
	 */
	public static int compareLists(List<Locant> a, List<Locant> b) {

		int n = Math.min(a.size(), b.size());
		for(int i = 0; i < n; i++) {
			int c = a.get(i).compareTo(b.get(i));
			if(c != 0) {
				return c;
			}
		}
		return Integer.compare(a.size(), b.size());
	}

	@Override
	public boolean equals(Object obj) {

		if(this == obj) {
			return true;
		}
		if(!(obj instanceof Locant)) {
			return false;
		}
		Locant other = (Locant)obj;
		return number == other.number && letter == other.letter && primes == other.primes && Objects.equals(secondary, other.secondary);
	}

	@Override
	public int hashCode() {

		return Objects.hash(number, letter, primes, secondary);
	}

	@Override
	public String toString() {

		if(number < 0) {
			return "N";
		}
		StringBuilder builder = new StringBuilder();
		builder.append(number);
		if(letter != 0) {
			builder.append(letter);
		}
		for(int i = 0; i < primes; i++) {
			builder.append('\'');
		}
		if(secondary != null) {
			builder.append("(").append(secondary).append(")");
		}
		return builder.toString();
	}
}