/*******************************************************************************
 * Copyright (c) 2025, 2026 Lablicate GmbH.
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
package net.openchrom.msd.extensions.cdk.preferences;

import org.eclipse.chemclipse.support.preferences.AbstractPreferenceSupplier;
import org.eclipse.chemclipse.support.preferences.IPreferenceSupplier;
import org.osgi.framework.FrameworkUtil;

public class PreferenceSupplier extends AbstractPreferenceSupplier {

	public static final String P_MIN_INTENSITY = "minIntensity";
	public static final double DEF_INTERNAL_STANDARDS = 0.0001;


	public static final String P_RDBE_RULE = "rdbeRule";
	public static final boolean DEF_RDBE_RULE = true;

	public static final String P_NITROGEN_RULE = "nitrogenRule";
	public static final boolean DEF_NITROGEN_RULE = true;

	public static IPreferenceSupplier INSTANCE() {

		return INSTANCE(PreferenceSupplier.class);
	}

	@Override
	public String getPreferenceNode() {

		return FrameworkUtil.getBundle(PreferenceSupplier.class).getSymbolicName();
	}

	@Override
	public void initializeDefaults() {

		putDefault(P_MIN_INTENSITY, DEF_INTERNAL_STANDARDS);
		putDefault(P_RDBE_RULE, DEF_RDBE_RULE);
		putDefault(P_NITROGEN_RULE, DEF_NITROGEN_RULE);
	}

	public static double getMinimumIntensity() {

		return INSTANCE().getDouble(P_MIN_INTENSITY);
	}

	public static boolean isRDBERule() {

		return INSTANCE().getBoolean(P_RDBE_RULE, DEF_RDBE_RULE);
	}

	public static boolean isNitrogenRule() {

		return INSTANCE().getBoolean(P_NITROGEN_RULE, DEF_NITROGEN_RULE);
	}
}