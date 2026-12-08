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
package net.openchrom.xxd.identifier.supplier.orthonym.model;

/**
 * The outcome of naming a structure: a verified name or a reasoned decline ('abstain').
 */
public final class OrthonymResult {

	public enum Tier {
		/**
		 * The name was read back by OPSIN to the InChIKey of the input.
		 */
		VERIFIED,
		/**
		 * No name could be verified. The engine never guesses.
		 */
		ABSTAIN
	}

	private final String smiles;
	private final String name;
	private final Tier tier;
	private final String reason;
	private final String inchiKey;

	private OrthonymResult(String smiles, String name, Tier tier, String reason, String inchiKey) {

		this.smiles = smiles;
		this.name = name;
		this.tier = tier;
		this.reason = reason;
		this.inchiKey = inchiKey;
	}

	static OrthonymResult verified(String smiles, String name, String inchiKey) {

		return new OrthonymResult(smiles, name, Tier.VERIFIED, "", inchiKey);
	}

	static OrthonymResult abstain(String smiles, String reason, String inchiKey) {

		return new OrthonymResult(smiles, "", Tier.ABSTAIN, reason, inchiKey);
	}

	public String getSmiles() {

		return smiles;
	}

	/**
	 * The verified IUPAC name or an empty string if the engine declined.
	 */
	public String getName() {

		return name;
	}

	public Tier getTier() {

		return tier;
	}

	public boolean isVerified() {

		return tier == Tier.VERIFIED;
	}

	/**
	 * The reason of a decline.
	 */
	public String getReason() {

		return reason;
	}

	/**
	 * The standard InChIKey of the input structure (null if not available).
	 */
	public String getInchiKey() {

		return inchiKey;
	}

	@Override
	public String toString() {

		return isVerified() ? name : "abstain: " + reason;
	}
}