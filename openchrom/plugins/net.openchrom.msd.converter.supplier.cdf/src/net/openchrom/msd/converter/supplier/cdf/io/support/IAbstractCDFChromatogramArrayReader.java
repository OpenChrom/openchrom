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
package net.openchrom.msd.converter.supplier.cdf.io.support;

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
	 * Returns the miscellaneous information string or an empty string if it is not stored.
	 * 
	 * @return String
	 */
	public String getMiscInfo();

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
	 * Returns the time stamp of the experiment creation or an empty string if it is not stored.
	 * 
	 * @return String
	 */
	public String getDateOfExperiment();

	/**
	 * Returns the unit of the total intensity, e.g. counts, or an empty string if it is not stored
	 * or only arbitrary intensity units are stored.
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

	/**
	 * Returns the retention time in milliseconds for the given scan.
	 * 
	 * @param scan
	 * @return int
	 */
	public int getScanAcquisitionTime(int scan);
}
