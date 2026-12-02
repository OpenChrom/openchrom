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

public enum ColorScheme {

	JMOL("Jmol", "jmol"), //
	RASMOL("RasMol", "rasmol");

	private final String label;
	private final String scheme;

	private ColorScheme(String label, String scheme) {

		this.label = label;
		this.scheme = scheme;
	}

	public String label() {

		return label;
	}

	/**
	 * Colors the atoms by element (CPK) with the given default color table.
	 */
	public String script() {

		return "set defaultColors " + scheme + "; color atoms cpk";
	}

	public static String[][] getOptions() {

		ColorScheme[] values = values();
		String[][] options = new String[values.length][2];
		for(int i = 0; i < values.length; i++) {
			options[i][0] = values[i].label();
			options[i][1] = values[i].name();
		}
		return options;
	}
}
