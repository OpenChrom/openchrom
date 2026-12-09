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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.openchrom.xxd.identifier.supplier.orthonym.model.Orthonym;
import net.openchrom.xxd.identifier.supplier.orthonym.model.OrthonymResult;

/**
 * Comparison with the reference implementation Orthonym (Python) on 750 structures
 * (orthonym_reference.tsv). The structures marked with 1 must get exactly the name of
 * Orthonym. The number of named structures and identical names must not decrease.
 * Raise the floors below when the port improves.
 */
public class OrthonymReference_Test {

	private static final String REFERENCE = "orthonym_reference.tsv";
	private static final int MIN_NAMED = 551;
	private static final int MIN_IDENTICAL = 426;

	@Test
	public void testReferenceNames() throws IOException {

		Orthonym orthonym = new Orthonym();
		List<String> failures = new ArrayList<>();
		int total = 0;
		int named = 0;
		int identical = 0;
		for(String[] entry : read()) {
			total++;
			String smiles = entry[0];
			String expected = entry[1];
			boolean required = "1".equals(entry[2]);
			OrthonymResult result = orthonym.getName(smiles);
			if(result.isVerified()) {
				named++;
				if(expected.equals(result.getName())) {
					identical++;
				} else if(required) {
					failures.add(smiles + " -> " + result.getName() + " (Orthonym: " + expected + ")");
				}
			} else if(required) {
				failures.add(smiles + " -> declined: " + result.getReason() + " (Orthonym: " + expected + ")");
			}
		}
		assertEquals(750, total);
		assertTrue(failures.isEmpty(), failures.size() + " names differ from Orthonym:\n" + String.join("\n", failures));
		assertTrue(named >= MIN_NAMED, "Named " + named + " of " + total + ", expected at least " + MIN_NAMED);
		assertTrue(identical >= MIN_IDENTICAL, "Identical " + identical + " of " + total + ", expected at least " + MIN_IDENTICAL);
	}

	private static List<String[]> read() throws IOException {

		List<String[]> entries = new ArrayList<>();
		try (InputStream inputStream = OrthonymReference_Test.class.getResourceAsStream(REFERENCE)) {
			assertNotNull(inputStream, REFERENCE);
			BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
			String line;
			while((line = reader.readLine()) != null) {
				if(line.isBlank() || line.startsWith("#")) {
					continue;
				}
				String[] parts = line.split("\t", -1);
				assertEquals(3, parts.length, line);
				entries.add(parts);
			}
		}
		return entries;
	}
}