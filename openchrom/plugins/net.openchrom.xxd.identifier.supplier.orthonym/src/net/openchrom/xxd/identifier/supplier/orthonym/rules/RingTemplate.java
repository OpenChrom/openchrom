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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A fused ring system with fixed numbering (P-25). The template is given by the peripheral
 * locants in cyclic order, interior atoms, the interior bonds and the heteroatom positions.
 */
public final class RingTemplate {

	private static final List<RingTemplate> TEMPLATES = new ArrayList<>();
	static {
		String naphthalene = "1,2,3,4,4a,5,6,7,8,8a";
		String naphthaleneBonds = "4a-8a";
		add("naphthalene", naphthalene, "", naphthaleneBonds, "");
		add("quinoline", naphthalene, "", naphthaleneBonds, "1:N");
		add("isoquinoline", naphthalene, "", naphthaleneBonds, "2:N");
		add("quinazoline", naphthalene, "", naphthaleneBonds, "1:N,3:N");
		add("quinoxaline", naphthalene, "", naphthaleneBonds, "1:N,4:N");
		add("cinnoline", naphthalene, "", naphthaleneBonds, "1:N,2:N");
		add("phthalazine", naphthalene, "", naphthaleneBonds, "2:N,3:N");
		add("1,8-naphthyridine", naphthalene, "", naphthaleneBonds, "1:N,8:N");
		add("1,5-naphthyridine", naphthalene, "", naphthaleneBonds, "1:N,5:N");
		add("pteridine", naphthalene, "", naphthaleneBonds, "1:N,3:N,5:N,8:N");
		add("1-benzopyran", naphthalene, "", naphthaleneBonds, "1:O");
		add("2-benzopyran", naphthalene, "", naphthaleneBonds, "2:O");
		add("1-benzothiopyran", naphthalene, "", naphthaleneBonds, "1:S");
		add("1,4-benzoxazine", naphthalene, "", naphthaleneBonds, "1:O,4:N");
		add("1,4-benzodioxine", naphthalene, "", naphthaleneBonds, "1:O,4:O");
		add("azulene", "1,2,3,3a,4,5,6,7,8,8a", "", "3a-8a", "");
		String indene = "1,2,3,3a,4,5,6,7,7a";
		String indeneBonds = "3a-7a";
		add("indene", indene, "", indeneBonds, "");
		add("indole", indene, "", indeneBonds, "1:N");
		add("isoindole", indene, "", indeneBonds, "2:N");
		add("1-benzofuran", indene, "", indeneBonds, "1:O");
		add("2-benzofuran", indene, "", indeneBonds, "2:O");
		add("1-benzothiophene", indene, "", indeneBonds, "1:S");
		add("2-benzothiophene", indene, "", indeneBonds, "2:S");
		add("benzimidazole", indene, "", indeneBonds, "1:N,3:N");
		add("indazole", indene, "", indeneBonds, "1:N,2:N");
		add("benzotriazole", indene, "", indeneBonds, "1:N,2:N,3:N");
		add("1,3-benzoxazole", indene, "", indeneBonds, "1:O,3:N");
		add("1,2-benzoxazole", indene, "", indeneBonds, "1:O,2:N");
		add("1,3-benzothiazole", indene, "", indeneBonds, "1:S,3:N");
		add("1,2-benzothiazole", indene, "", indeneBonds, "1:S,2:N");
		add("1,3-benzodioxole", indene, "", indeneBonds, "1:O,3:O");
		add("pyrrolo[2,3-b]pyridine", indene, "", indeneBonds, "1:N,7:N");
		add("purine", "1,2,3,4,9,8,7,5,6", "", "4-5", "1:N,3:N,7:N,9:N");
		String anthracene = "1,2,3,4,4a,10,10a,5,6,7,8,8a,9,9a";
		String anthraceneBonds = "4a-9a,8a-10a";
		add("anthracene", anthracene, "", anthraceneBonds, "");
		add("acridine", anthracene, "", anthraceneBonds, "10:N");
		add("xanthene", anthracene, "", anthraceneBonds, "10:O");
		add("thioxanthene", anthracene, "", anthraceneBonds, "10:S");
		String phenazine = "1,2,3,4,4a,5,5a,6,7,8,9,9a,10,10a";
		String phenazineBonds = "4a-10a,5a-9a";
		add("phenazine", phenazine, "", phenazineBonds, "5:N,10:N");
		add("phenothiazine", phenazine, "", phenazineBonds, "5:S,10:N");
		add("phenoxazine", phenazine, "", phenazineBonds, "5:O,10:N");
		add("thianthrene", phenazine, "", phenazineBonds, "5:S,10:S");
		add("oxanthrene", phenazine, "", phenazineBonds, "5:O,10:O");
		add("phenanthrene", "1,2,3,4,4a,4b,5,6,7,8,8a,9,10,10a", "", "4a-10a,4b-8a", "");
		add("phenanthridine", "1,2,3,4,4a,5,6,6a,7,8,9,10,10a,10b", "", "4a-10b,6a-10a", "5:N");
		String fluorene = "1,2,3,4,4a,4b,5,6,7,8,8a,9,9a";
		String fluoreneBonds = "4a-9a,4b-8a";
		add("fluorene", fluorene, "", fluoreneBonds, "");
		add("carbazole", fluorene, "", fluoreneBonds, "9:N");
		String dibenzofuran = "1,2,3,4,4a,5,5a,6,7,8,9,9a,9b";
		String dibenzofuranBonds = "4a-9b,5a-9a";
		add("dibenzo[b,d]furan", dibenzofuran, "", dibenzofuranBonds, "5:O");
		add("dibenzo[b,d]thiophene", dibenzofuran, "", dibenzofuranBonds, "5:S");
		add("acenaphthylene", "1,2,2a,3,4,5,5a,6,7,8,8a", "8b", "2a-8b,5a-8b,8a-8b", "");
		add("pyrene", "1,2,3,3a,4,5,5a,6,7,8,8a,9,10,10a", "10b,10c", "3a-10b,10a-10b,10b-10c,5a-10c,8a-10c", "");
		add("fluoranthene", "1,2,3,3a,4,5,6,6a,6b,7,8,9,10,10a,10b", "10c", "3a-10c,6a-10c,10b-10c,6b-10a", "");
		add("chrysene", "1,2,3,4,4a,4b,5,6,6a,7,8,9,10,10a,10b,11,12,12a", "", "4a-12a,4b-10b,6a-10a", "");
		add("tetracene", "1,2,3,4,4a,5,5a,6,6a,7,8,9,10,10a,11,11a,12,12a", "", "4a-12a,5a-11a,6a-10a", "");
		add("triphenylene", "1,2,3,4,4a,4b,5,6,7,8,8a,8b,9,10,11,12,12a,12b", "", "4a-12b,4b-8a,8b-12a", "");
		add("biphenylene", "1,2,3,4,4a,4b,5,6,7,8,8a,8b", "", "4a-8b,4b-8a", "");
		add("cyclopenta[a]phenanthrene", "1,2,3,4,5,6,7,8,14,15,16,17,13,12,11,9,10", "", "5-10,8-9,13-14", "");
		add("indolizine", "1,2,3,4,5,6,7,8,8a", "", "4-8a", "4:N");
		add("quinolizine", "1,2,3,4,5,6,7,8,9,9a", "", "5-9a", "5:N");
	}
	//
	private final String name;
	private final List<Locant> locants = new ArrayList<>();
	private final List<String> elements = new ArrayList<>();
	private final List<int[]> bonds = new ArrayList<>();

	private RingTemplate(String name) {

		this.name = name;
	}

	public static List<RingTemplate> getTemplates() {

		return Collections.unmodifiableList(TEMPLATES);
	}

	private static void add(String name, String periphery, String interior, String extraBonds, String heteroatoms) {

		RingTemplate template = new RingTemplate(name);
		String[] peripheral = periphery.split(",");
		for(String locant : peripheral) {
			template.locants.add(Locant.parse(locant));
			template.elements.add("C");
		}
		if(!interior.isEmpty()) {
			for(String locant : interior.split(",")) {
				template.locants.add(Locant.parse(locant));
				template.elements.add("C");
			}
		}
		for(int i = 0; i < peripheral.length; i++) {
			template.bonds.add(new int[]{i, (i + 1) % peripheral.length});
		}
		for(String bond : extraBonds.split(",")) {
			String[] parts = bond.split("-");
			template.bonds.add(new int[]{template.indexOf(parts[0]), template.indexOf(parts[1])});
		}
		if(!heteroatoms.isEmpty()) {
			for(String entry : heteroatoms.split(",")) {
				String[] parts = entry.split(":");
				template.elements.set(template.indexOf(parts[0]), parts[1]);
			}
		}
		TEMPLATES.add(template);
	}

	private int indexOf(String locant) {

		int index = locants.indexOf(Locant.parse(locant));
		if(index < 0) {
			throw new IllegalArgumentException("Unknown locant " + locant + " in " + name);
		}
		return index;
	}

	public String getName() {

		return name;
	}

	public int size() {

		return locants.size();
	}

	public Locant locant(int index) {

		return locants.get(index);
	}

	public String element(int index) {

		return elements.get(index);
	}

	public List<int[]> getBonds() {

		return bonds;
	}

	public int bondCount() {

		return bonds.size();
	}

	/**
	 * Index of the locant or -1.
	 */
	public int indexOf(Locant locant) {

		return locants.indexOf(locant);
	}
}