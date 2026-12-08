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

import java.util.Arrays;

/**
 * A characteristic group found in the structure.
 * <ul>
 * <li>carbon: the carbon atom of carbon including groups (C of -COOH, -CHO, -CN, ...), else -1</li>
 * <li>anchors: skeletal atoms that carry the group (the carbon itself for carbon including groups)</li>
 * <li>atoms: the heteroatoms owned by the group</li>
 * </ul>
 */
public final class Group {

	private final GroupType type;
	private final int carbon;
	private final int[] anchors;
	private final int[] atoms;
	private final int nitrogen;
	private final int linkOxygen;
	private final int halogen;

	public Group(GroupType type, int carbon, int[] anchors, int[] atoms, int nitrogen, int linkOxygen, int halogen) {

		this.type = type;
		this.carbon = carbon;
		this.anchors = anchors;
		this.atoms = atoms;
		this.nitrogen = nitrogen;
		this.linkOxygen = linkOxygen;
		this.halogen = halogen;
	}

	public GroupType getType() {

		return type;
	}

	public int getCarbon() {

		return carbon;
	}

	public int[] getAnchors() {

		return anchors;
	}

	public boolean isAnchor(int atom) {

		for(int a : anchors) {
			if(a == atom) {
				return true;
			}
		}
		return false;
	}

	public int[] getAtoms() {

		return atoms;
	}

	public boolean contains(int atom) {

		for(int a : atoms) {
			if(a == atom) {
				return true;
			}
		}
		return false;
	}

	public int getNitrogen() {

		return nitrogen;
	}

	public int getLinkOxygen() {

		return linkOxygen;
	}

	public int getHalogen() {

		return halogen;
	}

	@Override
	public String toString() {

		return type + " C=" + carbon + " anchors=" + Arrays.toString(anchors) + " atoms=" + Arrays.toString(atoms);
	}
}