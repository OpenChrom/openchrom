/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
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
 * Philip Wenig - initial API and implementation
 *******************************************************************************/
package net.openchrom.xxd.identifier.supplier.orthonym;

import org.junit.jupiter.api.Test;

/**
 * Rules of the preferred IUPAC names (PIN) that the port shares with Orthonym. Every expected
 * name below is the name Orthonym (Python) gives for the structure.
 */
public class OrthonymPinRules_Test {

	@Test
	public void testMultiplierElision() {

		/*
		 * The final 'a' of a multiplying prefix is elided before 'ol', 'amine' and 'one' (P-16.7.1).
		 */
		OrthonymNames_Test.assertNames(new Object[][]{ //
				{"OCC(O)C(O)C(O)C(O)CO", "hexane-1,2,3,4,5,6-hexol"}, //
				{"OC1C(O)C(O)C(O)C(O)C1O", "cyclohexane-1,2,3,4,5,6-hexol"}, //
				{"O=C1C(=O)C(=O)C(=O)CC1", "cyclohexane-1,2,3,4-tetrone"} //
		});
	}

	@Test
	public void testEnclosedPrefixes() {

		/*
		 * No hyphen between enclosing marks of adjacent prefixes (P-16.5.4).
		 */
		OrthonymNames_Test.assertNames(new Object[][]{ //
				{"O=C(c1ccc(O)cc1)c1ccc(O)cc1C", "(4-hydroxy-2-methylphenyl)(4-hydroxyphenyl)methanone"} //
		});
	}

	@Test
	public void testAmidoPrefixes() {

		/*
		 * Acylamino groups are cited as amido prefixes (P-66.1.1.4.4).
		 */
		OrthonymNames_Test.assertNames(new Object[][]{ //
				{"CC(=O)Nc1ccccc1", "N-phenylacetamide"}, //
				{"CCC(=O)NCC(=O)O", "propanamidoacetic acid"}, //
				{"O=C(NC(C)C(=O)O)c1ccccc1", "2-benzamidopropanoic acid"}, //
				{"NCC(=O)NCC(=O)O", "(2-aminoacetamido)acetic acid"}, //
				{"O=C(N[C@@H](C)C(=O)O)C1CCCN1", "(2S)-2-(pyrrolidine-2-carboxamido)propanoic acid"} //
		});
	}

	@Test
	public void testContractedOxyPrefixes() {

		/*
		 * Substituted methoxy, ethoxy, propoxy, butoxy and phenoxy (P-63.2.2.2).
		 */
		OrthonymNames_Test.assertNames(new Object[][]{ //
				{"Cc1cccc(OCC(O)CN)c1", "1-amino-3-(3-methylphenoxy)propan-2-ol"}, //
				{"CCCOC(C)OCCc1ccccc1", "[2-(1-propoxyethoxy)ethyl]benzene"}, //
				{"COCOC(=O)C", "methoxymethyl acetate"} //
		});
	}

	@Test
	public void testAmideAndEsterCarbonInChain() {

		/*
		 * The carbon atom of an amide or ester that is not the principal characteristic group
		 * belongs to the longest chain and is expressed by prefixes.
		 */
		OrthonymNames_Test.assertNames(new Object[][]{ //
				{"NC(=O)CCC(=O)O", "4-amino-4-oxobutanoic acid"}, //
				{"NC(=O)CC[C@H](N)C(=O)O", "(2S)-2,5-diamino-5-oxopentanoic acid"}, //
				{"OC(=O)CCC(=O)OCC", "4-ethoxy-4-oxobutanoic acid"} //
		});
	}

	@Test
	public void testEneYneEndings() {

		OrthonymNames_Test.assertNames(new Object[][]{ //
				{"C#CC#CC=CCCC(=O)O", "nona-4-en-6,8-diynoic acid"}, //
				{"C=CC#CC#CC(O)CC", "nona-8-en-4,6-diyn-3-ol"} //
		});
	}

	@Test
	public void testIons() {

		/*
		 * Anions are senior to cations, cations are senior to acids (P-41).
		 */
		OrthonymNames_Test.assertNames(new Object[][]{ //
				{"CCCCCCCCC(=O)[O-]", "nonanoate"}, //
				{"O=C([O-])c1ccccc1", "benzoate"}, //
				{"CC(=O)[O-]", "acetate"}, //
				{"[NH3+][C@@H](Cc1ccccc1)C(=O)[O-]", "(2S)-2-azaniumyl-3-phenylpropanoate"}, //
				{"CC(C)(C)[NH3+]", "2-methylpropan-2-aminium"}, //
				{"C[N+](C)(C)CCO", "2-hydroxy-N,N,N-trimethylethan-1-aminium"} //
		});
	}
}