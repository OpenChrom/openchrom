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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openscience.cdk.interfaces.IAtomContainer;
import org.openscience.cdk.silent.SilentChemObjectBuilder;
import org.openscience.cdk.smiles.SmilesParser;

import net.openchrom.xxd.identifier.supplier.orthonym.model.Orthonym;
import net.openchrom.xxd.identifier.supplier.orthonym.model.OrthonymResult;
import net.openchrom.xxd.identifier.supplier.orthonym.validation.RoundTrip;

import uk.ac.cam.ch.wwmm.opsin.NameToStructure;

/**
 * Independent check of the verification contract: OPSIN parses the emitted name
 * and the InChIKey of that structure equals the InChIKey of the input.
 */
public class OrthonymRoundTrip_Test {

	private static final String[] SMILES = {"CC(C)Cc1ccc(cc1)C(C)C(=O)O", "Cn1cnc2c1c(=O)n(C)c(=O)n2C", "CC1(C)C2CCC(C)(C2)C1=O", "OC[C@H]1OC(O)[C@H](O)[C@@H](O)[C@@H]1O", "CCCCCCCC/C=C\\CCCCCCCC(=O)O", "Clc1cc(Cl)c(cc1Cl)-c1cc(Cl)c(Cl)cc1Cl", "C[Si](C)(C)OC(=O)CCCCCCCCCCCCCCC", "COc1ccc(C=O)cc1O", "O=C1CCCc2ccccc12", "C[C@]12CC[C@H]3[C@@H](CCc4cc(O)ccc34)[C@@H]1CC[C@@H]2O"};

	@Test
	public void testInchiKeyIdentity() throws Exception {

		Orthonym orthonym = new Orthonym();
		NameToStructure opsin = NameToStructure.getInstance();
		SmilesParser parser = new SmilesParser(SilentChemObjectBuilder.getInstance());
		for(String smiles : SMILES) {
			OrthonymResult result = orthonym.getName(smiles);
			assertTrue(result.isVerified(), smiles + " -> " + result);
			String readBack = opsin.parseToSmiles(result.getName());
			assertNotNull(readBack, result.getName());
			IAtomContainer expected = parser.parseSmiles(smiles);
			IAtomContainer actual = parser.parseSmiles(readBack);
			assertEquals(RoundTrip.inchiKey(expected), RoundTrip.inchiKey(actual), result.getName());
			assertEquals(RoundTrip.inchiKey(expected), result.getInchiKey(), smiles);
		}
	}
}