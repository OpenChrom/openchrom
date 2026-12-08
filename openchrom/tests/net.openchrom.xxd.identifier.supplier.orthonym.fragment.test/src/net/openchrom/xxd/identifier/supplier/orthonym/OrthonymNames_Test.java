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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.openchrom.xxd.identifier.supplier.orthonym.model.Orthonym;
import net.openchrom.xxd.identifier.supplier.orthonym.model.OrthonymResult;

/**
 * Names generated for reference structures. Every name must also pass the
 * round trip verification (OPSIN read-back, identical InChIKey).
 */
public class OrthonymNames_Test {

	private static final Orthonym ORTHONYM = new Orthonym();

	static void assertNames(Object[][] cases) {

		for(Object[] entry : cases) {
			OrthonymResult result = ORTHONYM.getName((String)entry[0]);
			assertTrue(result.isVerified(), entry[0] + " -> " + result);
			assertEquals(entry[1], result.getName(), (String)entry[0]);
		}
	}

	@Test
	public void testCommonCompounds() {

		assertNames(new Object[][]{{"C", "methane"}, {"CCO", "ethanol"}, {"CC(C)O", "propan-2-ol"}, {"CC(C)CO", "2-methylpropan-1-ol"}, {"CCCCC(=O)O", "pentanoic acid"}, {"CC(=O)O", "acetic acid"}, {"C=O", "formaldehyde"}, {"CC(=O)C", "propan-2-one"}, {"CC(=O)OCC", "ethyl acetate"}, {"CC(=O)Oc1ccccc1C(=O)O", "2-(acetyloxy)benzoic acid"}, {"Cc1ccccc1", "methylbenzene"}, {"Oc1ccccc1", "phenol"}, {"Nc1ccccc1", "aniline"}, {"CCN(CC)CC", "N,N-diethylethanamine"}, {"CN(C)C=O", "N,N-dimethylformamide"}, {"CC#N", "acetonitrile"}, {"ClC(Cl)Cl", "trichloromethane"}, {"CCOCC", "ethoxyethane"}, {"C=CC=C", "buta-1,3-diene"}, {"C#CC", "prop-1-yne"}, {"OCC(O)CO", "propane-1,2,3-triol"}, {"CC(C)(C)C", "2,2-dimethylpropane"}, {"c1ccncc1", "pyridine"}, {"Cn1cccc1", "1-methyl-1H-pyrrole"}, {"c1ccoc1", "furan"}, {"C1CCCCC1O", "cyclohexanol"}, {"C1COCCN1", "morpholine"}, {"O=C1CCCO1", "oxolan-2-one"}, {"c1ccc2[nH]ccc2c1", "1H-indole"}, {"c1ccc2ncccc2c1", "quinoline"}, {"Cn1cnc2c1c(=O)n(C)c(=O)n2C", "1,3,7-trimethyl-3,7-dihydro-1H-purine-2,6-dione"}, {"CC(=O)c1ccccc1", "1-phenylethan-1-one"}, {"[O-][N+](=O)c1ccccc1", "nitrobenzene"}, {"CC(C)Cc1ccc(cc1)C(C)C(=O)O", "2-[4-(2-methylpropyl)phenyl]propanoic acid"}, {"CC1(C)C2CCC(C)(C2)C1=O", "1,3,3-trimethylbicyclo[2.2.1]heptan-2-one"}, {"CC12CCC(CC1)C(C)(C)O2", "1,3,3-trimethyl-2-oxabicyclo[2.2.2]octane"}, {"CC1=CCC2CC1C2(C)C", "2,6,6-trimethylbicyclo[3.1.1]hept-2-ene"}, {"C1CCC2(CC1)CCCC2", "spiro[4.5]decane"}, {"c1ccc2c(c1)oc1ccccc12", "dibenzo[b,d]furan"}, {"COc1ccc(C=O)cc1O", "3-hydroxy-4-methoxybenzaldehyde"}, {"ClC(=O)c1ccccc1", "benzoyl chloride"}, {"O=c1cccc[nH]1", "pyridin-2(1H)-one"}, {"O=C1CCc2ccccc21", "2,3-dihydro-1H-inden-1-one"}, {"O=C1CCCc2ccccc12", "3,4-dihydronaphthalen-1(2H)-one"}, {"c1ccc2c(c1)Cc1ccccc1-2", "9H-fluorene"}, {"CCS", "ethanethiol"}, {"C1=CCC=C1", "cyclopenta-1,3-diene"}, {"OCCN", "2-aminoethan-1-ol"}, {"CC(C)(C)NC(=O)C", "N-tert-butylacetamide"},});
	}

	@Test
	public void testRingAssembliesAndSilicon() {

		assertNames(new Object[][]{{"c1ccc(cc1)-c1ccccc1", "1,1'-biphenyl"}, {"Clc1ccc(cc1)-c1ccc(Cl)cc1", "4,4'-dichloro-1,1'-biphenyl"}, {"Oc1ccc(cc1)-c1ccccc1", "[1,1'-biphenyl]-4-ol"}, {"Clc1cc(Cl)c(cc1Cl)-c1cc(Cl)c(Cl)cc1Cl", "2,2',4,4',5,5'-hexachloro-1,1'-biphenyl"}, {"C[Si](C)(C)Oc1ccccc1", "trimethyl(phenoxy)silane"}, {"C[Si](C)(C)OC(=O)CCCCCCCCCCCCCCC", "trimethylsilyl hexadecanoate"}, {"C[Si](C)(C)O[Si](C)(C)C", "trimethyl[(trimethylsilyl)oxy]silane"}, {"C[Si](C)(C)Cl", "chloro(trimethyl)silane"}, {"C[Si](C)(C)OC(=O)CC(O[Si](C)(C)C)C(=O)O[Si](C)(C)C", "bis(trimethylsilyl) 2-[(trimethylsilyl)oxy]butanedioate"},});
	}

	@Test
	public void testStereo() {

		assertNames(new Object[][]{{"C[C@H](O)CC", "(2S)-butan-2-ol"}, {"C[C@@H](O)CC", "(2R)-butan-2-ol"}, {"C/C=C/C", "(2E)-but-2-ene"}, {"C/C=C\\C", "(2Z)-but-2-ene"}, {"C[C@@H](N)C(=O)O", "(2R)-2-aminopropanoic acid"}, {"C[C@H](N)C(=O)O", "(2S)-2-aminopropanoic acid"}, {"CCCCCCCC/C=C\\CCCCCCCC(=O)O", "(9Z)-octadec-9-enoic acid"}, {"CC(C)CCC[C@@H](C)[C@H]1CC[C@H]2[C@@H]3CC=C4C[C@@H](O)CC[C@]4(C)[C@H]3CC[C@]12C", "(3S,8S,9S,10R,13R,14S,17R)-10,13-dimethyl-17-[(2R)-6-methylheptan-2-yl]-2,3,4,7,8,9,10,11,12,13,14,15,16,17-tetradecahydro-1H-cyclopenta[a]phenanthren-3-ol"}, {"C[C@]12CC[C@H]3[C@@H](CCc4cc(O)ccc34)[C@@H]1CC[C@@H]2O", "(8R,9S,13S,14S,17S)-13-methyl-7,8,9,11,12,13,14,15,16,17-decahydro-6H-cyclopenta[a]phenanthrene-3,17-diol"},});
	}
}