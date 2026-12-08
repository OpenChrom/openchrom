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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import net.openchrom.xxd.identifier.supplier.orthonym.model.Orthonym;
import net.openchrom.xxd.identifier.supplier.orthonym.model.OrthonymResult;
import net.openchrom.xxd.identifier.supplier.orthonym.rules.RingTemplate;

import uk.ac.cam.ch.wwmm.opsin.NameToStructure;

/**
 * Validates the fixed numbering of the fused ring templates against OPSIN:
 * a chlorine at each substitutable carbon locant must give a verified name.
 */
public class RingTemplate_Test {

	@Test
	public void testUniqueNames() {

		Set<String> names = new HashSet<>();
		for(RingTemplate template : RingTemplate.getTemplates()) {
			assertTrue(names.add(template.getName()), template.getName());
		}
	}

	@Test
	public void testNumberingAgainstOpsin() {

		NameToStructure opsin = NameToStructure.getInstance();
		Orthonym orthonym = new Orthonym();
		int checked = 0;
		for(RingTemplate template : RingTemplate.getTemplates()) {
			int perTemplate = 0;
			for(int i = 0; i < template.size(); i++) {
				if(!"C".equals(template.element(i))) {
					continue;
				}
				String name = template.locant(i) + "-chloro" + template.getName();
				String smiles = opsin.parseToSmiles(name);
				if(smiles == null) {
					continue; // e.g. fusion atoms
				}
				OrthonymResult result = orthonym.getName(smiles);
				assertTrue(result.isVerified(), name + " -> " + result);
				perTemplate++;
			}
			assertFalse(perTemplate == 0, template.getName());
			checked += perTemplate;
		}
		assertTrue(checked > 500, "checked " + checked);
	}

	@Test
	public void testParentNames() {

		Orthonym orthonym = new Orthonym();
		assertEquals("naphthalene", orthonym.getName("c1ccc2ccccc2c1").getName());
		assertEquals("anthracene", orthonym.getName("c1ccc2cc3ccccc3cc2c1").getName());
		assertEquals("phenanthrene", orthonym.getName("c1ccc2c(c1)ccc1ccccc12").getName());
		assertEquals("pyrene", orthonym.getName("c1cc2ccc3cccc4ccc(c1)c2c34").getName());
	}
}