/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Matthias Mailänder - initial API and implementation
 *******************************************************************************/
package net.openchrom.chromatogram.xxd.identifier.supplier.jmol.ui.preferences;

public enum RenderStyle {

	BALL_AND_STICK("Ball and Stick", "spacefill 23%; wireframe 0.15"), //
	STICKS("Sticks", "spacefill off; wireframe 0.15"), //
	SPACEFILL("Spacefill", "spacefill 100%; wireframe off"), //
	WIREFRAME("Wireframe", "spacefill off; wireframe on");

	private final String label;
	private final String script;

	private RenderStyle(String label, String script) {

		this.label = label;
		this.script = script;
	}

	public String label() {

		return label;
	}

	public String script() {

		return script;
	}

	public static String[][] getOptions() {

		RenderStyle[] values = values();
		String[][] options = new String[values.length][2];
		for(int i = 0; i < values.length; i++) {
			options[i][0] = values[i].label();
			options[i][1] = values[i].name();
		}
		return options;
	}
}
