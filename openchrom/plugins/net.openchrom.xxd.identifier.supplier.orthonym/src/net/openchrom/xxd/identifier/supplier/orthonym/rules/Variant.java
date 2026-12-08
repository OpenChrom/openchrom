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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One numbering of a parent hydride, together with the hydro prefixes, indicated and
 * added hydrogen and the multiple bonds that follow from it.
 */
public final class Variant {

	private final Map<Integer, Locant> locants;
	public final List<Locant> heteroLocants = new ArrayList<>();
	public final List<Locant> heteroOrderLocants = new ArrayList<>();
	public final List<Locant> indicatedHydrogen = new ArrayList<>();
	public final List<Locant> hydro = new ArrayList<>();
	public final List<Locant> enes = new ArrayList<>();
	public final List<Locant> ynes = new ArrayList<>();
	/*
	 * Exocyclic double bond positions that are not counted as hydro positions.
	 */
	public int keptOxo = 0;
	/*
	 * Added hydrogen, e.g. pyridin-2(1H)-one: addedHydrogen = 1, addedHydrogenAtom = 2.
	 */
	public Locant addedHydrogen = null;
	public int addedHydrogenAnchor = -1;
	/*
	 * Parent specific data, e.g. the template permutation.
	 */
	public Object data;

	public Variant(Map<Integer, Locant> locants) {

		this.locants = locants;
	}

	public Variant copy() {

		Variant variant = new Variant(new HashMap<>(locants));
		variant.heteroLocants.addAll(heteroLocants);
		variant.heteroOrderLocants.addAll(heteroOrderLocants);
		variant.indicatedHydrogen.addAll(indicatedHydrogen);
		variant.hydro.addAll(hydro);
		variant.enes.addAll(enes);
		variant.ynes.addAll(ynes);
		variant.keptOxo = keptOxo;
		variant.addedHydrogen = addedHydrogen;
		variant.addedHydrogenAnchor = addedHydrogenAnchor;
		variant.data = data;
		return variant;
	}

	public Locant locant(int atom) {

		return locants.get(atom);
	}

	public Map<Integer, Locant> getLocants() {

		return locants;
	}

	/**
	 * Hydro prefixes, 'ene' and 'yne' endings all together (P-31.1.4.2.4).
	 */
	public List<Locant> unsaturation() {

		List<Locant> list = new ArrayList<>(hydro);
		list.addAll(enes);
		list.addAll(ynes);
		Collections.sort(list);
		return list;
	}

	public void sort() {

		Collections.sort(heteroLocants);
		Collections.sort(indicatedHydrogen);
		Collections.sort(hydro);
		Collections.sort(enes);
		Collections.sort(ynes);
	}
}