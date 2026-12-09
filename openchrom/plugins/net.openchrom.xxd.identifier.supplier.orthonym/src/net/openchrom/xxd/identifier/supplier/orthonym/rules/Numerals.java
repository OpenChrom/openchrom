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

import net.openchrom.xxd.identifier.supplier.orthonym.perception.NamingException;

/**
 * Numerical terms (IUPAC 2013, P-14.2): stems of saturated hydrocarbons and multiplying prefixes.
 */
public final class Numerals {

	private static final String[] SIMPLE = {"", "meth", "eth", "prop", "but", "pent", "hex", "hept", "oct", "non", "dec", "undec"};
	private static final String[] UNITS = {"", "hen", "do", "tri", "tetra", "penta", "hexa", "hepta", "octa", "nona"};
	private static final String[] TENS = {"", "dec", "icos", "triacont", "tetracont", "pentacont", "hexacont", "heptacont", "octacont", "nonacont"};
	private static final String[] MULTIPLIERS = {"", "", "di", "tri", "tetra", "penta", "hexa", "hepta", "octa", "nona", "deca"};

	private Numerals() {

	}

	/**
	 * Stem of the alkane with n carbon atoms, e.g. 4 = but, 20 = icos, 22 = docos.
	 */
	public static String alkaneStem(int n) throws NamingException {

		if(n <= 0 || n > 99) {
			throw new NamingException("Chain length not supported: " + n);
		}
		if(n < SIMPLE.length) {
			return SIMPLE[n];
		}
		int units = n % 10;
		int tens = n / 10;
		if(n == 12) {
			return "dodec";
		}
		if(tens == 2) {
			if(units == 0) {
				return "icos";
			} else if(units == 1) {
				return "henicos";
			} else {
				return UNITS[units] + "cos";
			}
		}
		return UNITS[units] + TENS[tens];
	}

	/**
	 * Basic multiplying prefix: 2 = di, 3 = tri ...
	 */
	public static String multiplier(int n) throws NamingException {

		if(n < MULTIPLIERS.length) {
			return MULTIPLIERS[n];
		}
		return alkaneStem(n) + "a";
	}

	/**
	 * Joins a multiplying prefix and a suffix. The final 'a' of the prefix is elided before
	 * the suffixes 'ol', 'amine' and 'one' (P-16.7.1: tetrol, tetramine, tetrone).
	 */
	public static String joinSuffix(String multiplier, String suffix) {

		if(multiplier.endsWith("a") && (suffix.equals("ol") || suffix.equals("amine") || suffix.equals("one"))) {
			return multiplier.substring(0, multiplier.length() - 1) + suffix;
		}
		return multiplier + suffix;
	}

	/**
	 * Multiplying prefix for compound substituents: 2 = bis, 3 = tris, 4 = tetrakis ...
	 */
	public static String complexMultiplier(int n) throws NamingException {

		if(n == 1) {
			return "";
		}
		if(n == 2) {
			return "bis";
		}
		if(n == 3) {
			return "tris";
		}
		return multiplier(n) + "kis";
	}
}