/*******************************************************************************
 * Copyright (c) 2013, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Philip Wenig - initial API and implementation
 *******************************************************************************/
package net.openchrom.xxd.converter.supplier.cdf.io.support;

import org.eclipse.chemclipse.model.core.IChromatogram;

import ucar.nc2.NetcdfFile;

public interface IAbstractCDFChromatogramArrayReader {

	/**
	 * Returns the number of stored scans.
	 *
	 * @return int
	 */
	public int getNumberOfScans();

	/**
	 * Returns the scan delay in milliseconds.
	 *
	 * @return int
	 */
	public int getScanDelay();

	/**
	 * Returns the scan interval in milliseconds.
	 *
	 * @return
	 */
	public int getScanInterval();

	/**
	 * Returns the operator string or an empty string if it is not stored.
	 *
	 * @return String
	 */
	public String getOperator();

	/**
	 * Returns the time stamp of the file creation or an empty string if it is not stored.
	 *
	 * @return String
	 */
	public String getDate();

	/**
	 * Returns the unit of the detector signal, e.g. AU or mV, or an empty string if it is not stored.
	 *
	 * @return String
	 */
	public String getDetectorUnit();

	/**
	 * Returns the detector unit as intensity axis unit, with common spellings
	 * normalized, e.g. "MV" to mV or "uVolts" to µV. An empty string is returned if it is not stored.
	 *
	 * @return String
	 */
	public String getIntensityUnit();

	/**
	 * Returns the net cdf file.
	 *
	 * @return NetcdfFile
	 */
	public NetcdfFile getChromatogram();

	public float getIntensity(int scan);

	public void readPeakTable(IChromatogram vendorChromatogram);
}
