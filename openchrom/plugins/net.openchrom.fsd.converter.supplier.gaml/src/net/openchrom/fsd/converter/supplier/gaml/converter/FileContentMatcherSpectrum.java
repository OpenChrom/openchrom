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
package net.openchrom.fsd.converter.supplier.gaml.converter;

import java.io.File;

public class FileContentMatcherSpectrum extends AbstractFileContentMatcherFluorescence {

	@Override
	public boolean checkFileFormat(File file) {

		int excitations = getExcitationCount(file);
		return excitations != NO_FLUORESCENCE && excitations <= 1;
	}
}
