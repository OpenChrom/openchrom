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

import org.eclipse.chemclipse.support.preferences.AbstractPreferenceSupplier;
import org.eclipse.chemclipse.support.preferences.IPreferenceSupplier;
import org.osgi.framework.FrameworkUtil;

public class PreferenceSupplier extends AbstractPreferenceSupplier {

	public static final int MIN_ZOOM = 5;
	public static final int MAX_ZOOM = 400;

	public static final int MIN_ROTATION = -180;
	public static final int MAX_ROTATION = 180;

	public static final String P_COLOR_SCHEME = "colorScheme";
	public static final String DEF_COLOR_SCHEME = ColorScheme.JMOL.name();

	public static final String P_RENDER_STYLE = "renderStyle";
	public static final String DEF_RENDER_STYLE = RenderStyle.BALL_AND_STICK.name();

	public static final String P_ZOOM = "zoom";
	public static final int DEF_ZOOM = 25;

	public static final String P_ATOM_LABELS = "atomLabels";
	public static final boolean DEF_ATOM_LABELS = false;

	public static final String P_ROTATION_X = "rotationX";
	public static final int DEF_ROTATION_X = 0;

	public static final String P_ROTATION_Y = "rotationY";
	public static final int DEF_ROTATION_Y = 0;

	public static IPreferenceSupplier INSTANCE() {

		return INSTANCE(PreferenceSupplier.class);
	}

	@Override
	public String getPreferenceNode() {

		return FrameworkUtil.getBundle(PreferenceSupplier.class).getSymbolicName();
	}

	@Override
	public void initializeDefaults() {

		putDefault(P_COLOR_SCHEME, DEF_COLOR_SCHEME);
		putDefault(P_RENDER_STYLE, DEF_RENDER_STYLE);
		putDefault(P_ZOOM, Integer.toString(DEF_ZOOM));
		putDefault(P_ATOM_LABELS, Boolean.toString(DEF_ATOM_LABELS));
		putDefault(P_ROTATION_X, Integer.toString(DEF_ROTATION_X));
		putDefault(P_ROTATION_Y, Integer.toString(DEF_ROTATION_Y));
	}

	public static ColorScheme getColorScheme() {

		try {
			return ColorScheme.valueOf(INSTANCE().get(P_COLOR_SCHEME, DEF_COLOR_SCHEME));
		} catch(IllegalArgumentException e) {
			return ColorScheme.JMOL;
		}
	}

	public static RenderStyle getRenderStyle() {

		try {
			return RenderStyle.valueOf(INSTANCE().get(P_RENDER_STYLE, DEF_RENDER_STYLE));
		} catch(IllegalArgumentException e) {
			return RenderStyle.BALL_AND_STICK;
		}
	}

	public static int getZoom() {

		return INSTANCE().getInteger(P_ZOOM);
	}

	public static boolean isAtomLabels() {

		return INSTANCE().getBoolean(P_ATOM_LABELS);
	}

	public static int getRotationX() {

		return INSTANCE().getInteger(P_ROTATION_X);
	}

	public static int getRotationY() {

		return INSTANCE().getInteger(P_ROTATION_Y);
	}
}
