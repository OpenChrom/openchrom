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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.openchrom.xxd.identifier.supplier.orthonym.perception.MolGraph;

/**
 * The mononuclear parent hydride silane, SiH4 (P-21.1). Silicon is senior to carbon
 * in the selection of the parent hydride (P-44.1.2), e.g. trimethyl(phenoxy)silane.
 * As substituent prefix it is 'silyl', e.g. trimethylsilyl.
 */
public final class SilaneParent extends Parent {

	public SilaneParent(MolGraph graph, int atom) {

		super(graph, new int[]{atom});
	}

	@Override
	public boolean isRing() {

		return false;
	}

	@Override
	public boolean isHomogeneous() {

		return true;
	}

	@Override
	public List<Variant> variants(Set<Integer> exocyclicDouble, Set<Integer> suffixKetones) {

		Map<Integer, Locant> map = new HashMap<>();
		map.put(atoms[0], Locant.of(1));
		List<Variant> variants = new ArrayList<>();
		variants.add(new Variant(map));
		return variants;
	}

	@Override
	public String core(Variant variant, boolean omitLocants) {

		return "silane";
	}
}