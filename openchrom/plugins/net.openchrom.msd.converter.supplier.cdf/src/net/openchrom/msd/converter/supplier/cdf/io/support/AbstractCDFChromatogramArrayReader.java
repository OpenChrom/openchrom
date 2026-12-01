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

import java.io.IOException;

import org.eclipse.chemclipse.model.core.IChromatogramOverview;

import net.openchrom.msd.converter.supplier.cdf.exceptions.NoCDFVariableDataFound;
import net.openchrom.msd.converter.supplier.cdf.exceptions.NotEnoughScanDataStored;

import ucar.ma2.ArrayDouble;
import ucar.nc2.Attribute;
import ucar.nc2.Dimension;
import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;

public abstract class AbstractCDFChromatogramArrayReader implements IAbstractCDFChromatogramArrayReader {

	private NetcdfFile chromatogram;
	private Dimension scans;
	private ArrayDouble.D1 valueArrayScanAcquisitionTime;

	protected AbstractCDFChromatogramArrayReader(NetcdfFile chromatogram) throws IOException, NoCDFVariableDataFound, NotEnoughScanDataStored {

		this.chromatogram = chromatogram;
		initializeVariables();
	}

	private void initializeVariables() throws IOException, NoCDFVariableDataFound, NotEnoughScanDataStored {

		String variable;
		String dimension;
		variable = CDFConstants.VARIABLE_SCAN_ACQUISITION_TIME;
		Variable valuesScanAcquisitionTime = chromatogram.findVariable(variable);
		if(valuesScanAcquisitionTime == null) {
			throw new NoCDFVariableDataFound("There could be no data found for the variable: " + variable);
		}
		dimension = CDFConstants.DIMENSION_SCAN_NUMBER;
		scans = chromatogram.findDimension(dimension);
		if(scans == null) {
			throw new NoCDFVariableDataFound("There could be no data found for the variable: " + dimension);
		}
		/*
		 * Direct inlet probe measurements store a single scan only,
		 * e.g. a continuum spectrum acquired without chromatography.
		 */
		if(scans.getLength() < 1) {
			throw new NotEnoughScanDataStored();
		}
		valueArrayScanAcquisitionTime = (ArrayDouble.D1)valuesScanAcquisitionTime.read();
	}

	// ------------------------------------------------IAbstractCDFChromatogramArrayReader
	@Override
	public int getNumberOfScans() {

		return scans.getLength();
	}

	@Override
	public int getScanDelay() {

		return (int)Math.round(valueArrayScanAcquisitionTime.get(0) * IChromatogramOverview.SECOND_CORRELATION_FACTOR);
	}

	@Override
	public int getScanInterval() {

		/*
		 * A single scan has no interval.
		 */
		if(scans.getLength() < 2) {
			return 0;
		}
		double interval = 0;
		int massSpectra = scans.getLength() / (10 * 4);
		if(massSpectra < 2) {
			massSpectra = 2;
		}
		massSpectra = Math.min(massSpectra, scans.getLength());
		for(int i = 0; i < massSpectra - 1; i++) {
			interval += (valueArrayScanAcquisitionTime.get(i + 1) - valueArrayScanAcquisitionTime.get(i));
		}
		return (int)Math.round((interval / (massSpectra - 1)) * IChromatogramOverview.SECOND_CORRELATION_FACTOR);
	}

	@Override
	public String getMiscInfo() {

		return getAttribute(CDFConstants.ATTRIBUTE_EXPERIMENT_TITLE);
	}

	@Override
	public String getOperator() {

		return getAttribute(CDFConstants.ATTRIBUTE_OPERATOR_NAME);
	}

	@Override
	public String getDate() {

		return getAttribute(CDFConstants.ATTRIBUTE_NETCDF_FILE_DATE_TIME_STAMP);
	}

	@Override
	public String getDateOfExperiment() {

		return getAttribute(CDFConstants.ATTRIBUTE_EXPERIMENT_DATE_TIME_STAMP);
	}

	@Override
	public String getIntensityUnit() {

		String unit = getVariableAttribute(CDFConstants.VARIABLE_TOTAL_INTENSITY, CDFConstants.ATTRIBUTE_UNITS);
		if(unit.isEmpty()) {
			unit = getAttribute(CDFConstants.ATTRIBUTE_TOTAL_INTENSITY_UNITS);
		}
		if(unit.isEmpty()) {
			unit = getVariableAttribute(CDFConstants.VARIABLE_INTENSITY_VALUES, CDFConstants.ATTRIBUTE_UNITS);
		}
		if(unit.isEmpty()) {
			unit = getAttribute(CDFConstants.ATTRIBUTE_INTENSITY_AXIS_UNITS);
		}
		/*
		 * The AIA/ANDI MS template enumerates the units.
		 * Arbitrary intensity units carry no information for the axis title.
		 */
		switch(unit.toLowerCase()) {
			case "arbitrary intensity units":
				return "";
			case "total counts":
				return "counts";
			case "counts per second":
				return "counts/s";
			case "volts":
				return "V";
			default:
				return unit;
		}
	}

	/**
	 * Returns the trimmed value of the variable attribute or an empty string if it is not stored.
	 */
	private String getVariableAttribute(String variableName, String name) {

		Variable variable = chromatogram.findVariable(variableName);
		if(variable == null) {
			return "";
		}
		Attribute attribute = variable.findAttribute(name);
		if(attribute == null || !attribute.isString()) {
			return "";
		}
		return attribute.getStringValue().trim();
	}

	/**
	 * Returns the trimmed value of the global attribute or an empty string if it is not stored.
	 */
	private String getAttribute(String name) {

		Attribute attribute = chromatogram.findGlobalAttribute(name);
		if(attribute == null) {
			return "";
		}
		return attribute.getStringValue().trim();
	}

	@Override
	public NetcdfFile getChromatogram() {

		return this.chromatogram;
	}

	@Override
	public int getScanAcquisitionTime(int scan) {

		// Decrement scan because the array has another index.
		return (int)Math.round(valueArrayScanAcquisitionTime.get(--scan) * IChromatogramOverview.SECOND_CORRELATION_FACTOR);
	}
}
