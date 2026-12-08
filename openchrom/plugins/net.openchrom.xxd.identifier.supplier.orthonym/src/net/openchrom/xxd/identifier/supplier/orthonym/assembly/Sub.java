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

/**
 * The name of a substituent prefix, e.g. 'methyl', '4-chlorophenyl', '(2S)-butan-2-yl'.
 * Compound prefixes are enclosed in parentheses, brackets and braces when cited (P-16.5).
 */
public final class Sub {

	private static final char[] OPEN = {'(', '[', '{'};
	private static final char[] CLOSE = {')', ']', '}'};
	//
	private final String name;
	private final boolean compound;
	private final int depth;

	public Sub(String name, boolean compound, int depth) {

		this.name = name;
		this.compound = compound;
		this.depth = depth;
	}

	public static Sub simple(String name) {

		return new Sub(name, false, 0);
	}

	public String getName() {

		return name;
	}

	public boolean isCompound() {

		return compound;
	}

	/**
	 * Number of enclosing levels within the name.
	 */
	public int getDepth() {

		return depth;
	}

	/**
	 * The name in enclosing marks, e.g. (4-chlorophenyl).
	 */
	public String enclosed() {

		int index = depth % 3;
		return OPEN[index] + name + CLOSE[index];
	}

	/**
	 * Key for the alphanumerical order (P-14.5): italic prefixes, locants and enclosing marks are ignored.
	 */
	public String sortKey() {

		String key = name.replaceAll("\\([^()]*\u00A7[^()]*\\)-", "");
		key = key.replace("tert-", "").replace("sec-", "");
		key = key.replaceAll("[0-9]+[a-z]?'*", "");
		key = key.replaceAll("[^a-z]", "");
		return key;
	}

	@Override
	public String toString() {

		return name;
	}
}