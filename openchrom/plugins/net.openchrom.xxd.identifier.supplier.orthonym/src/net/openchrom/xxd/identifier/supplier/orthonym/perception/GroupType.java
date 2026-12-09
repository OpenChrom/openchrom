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

/**
 * Characteristic groups that may be cited as suffix, in decreasing order of
 * seniority (IUPAC 2013, P-41). The ordinal is the seniority rank.
 */
public enum GroupType {

	CARBOXYLATE(true, "oate", "carboxylate"), // anions are senior to cations (P-41)
	AMINIUM(false, "aminium", "aminium"), // cations are senior to acids (P-41)
	ACID(true, "oic acid", "carboxylic acid"), //
	ESTER(true, "oate", "carboxylate"), //
	ACID_HALIDE(true, "oyl", "carbonyl"), //
	AMIDE(true, "amide", "carboxamide"), //
	NITRILE(true, "nitrile", "carbonitrile"), //
	ALDEHYDE(true, "al", "carbaldehyde"), //
	KETONE(false, "one", "one"), //
	ALCOHOL(false, "ol", "ol"), //
	THIOL(false, "thiol", "thiol"), //
	AMINE(false, "amine", "amine");

	private final boolean carbonIncluded;
	private final String chainSuffix;
	private final String ringSuffix;

	private GroupType(boolean carbonIncluded, String chainSuffix, String ringSuffix) {

		this.carbonIncluded = carbonIncluded;
		this.chainSuffix = chainSuffix;
		this.ringSuffix = ringSuffix;
	}

	/**
	 * True if the group contains a carbon atom (-COOH, -CHO, -CN ...).
	 */
	public boolean isCarbonIncluded() {

		return carbonIncluded;
	}

	/**
	 * Suffix if the carbon atom of the group is part of the parent chain.
	 */
	public String getChainSuffix() {

		return chainSuffix;
	}

	/**
	 * Suffix if the carbon atom of the group is not part of the parent.
	 */
	public String getRingSuffix() {

		return ringSuffix;
	}
}