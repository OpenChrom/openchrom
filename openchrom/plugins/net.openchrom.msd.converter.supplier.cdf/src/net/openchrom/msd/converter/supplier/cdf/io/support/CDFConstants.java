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

/**
 * This class stores all the dimensions, variables and attributes which are
 * important to read and write a valid cdf file.
 */
public class CDFConstants {

	private CDFConstants() {

	}

	public static final String DIMENSION_2_BYTE_STRING = "_2_byte_string";
	public static final String DIMENSION_4_BYTE_STRING = "_4_byte_string";
	public static final String DIMENSION_8_BYTE_STRING = "_8_byte_string";
	public static final String DIMENSION_16_BYTE_STRING = "_16_byte_string";
	public static final String DIMENSION_32_BYTE_STRING = "_32_byte_string";
	public static final String DIMENSION_64_BYTE_STRING = "_64_byte_string";
	public static final String DIMENSION_128_BYTE_STRING = "_128_byte_string";
	public static final String DIMENSION_255_BYTE_STRING = "_255_byte_string";
	public static final String DIMENSION_RANGE = "range";
	public static final String DIMENSION_POINT_NUMBER = "point_number";
	public static final String DIMENSION_ERROR_NUMBER = "error_number";
	public static final String DIMENSION_SCAN_NUMBER = "scan_number";
	public static final String DIMENSION_INSTRUMENT_NUMBER = "instrument_number";
	public static final String VARIABLE_A_D_SAMPLING_RATE = "a_d_sampling_rate";
	public static final String VARIABLE_A_D_COADDITION_FACTOR = "a_d_coaddition_factor";
	public static final String VARIABLE_SCAN_ACQUISITION_TIME = "scan_acquisition_time";
	public static final String VARIABLE_SCAN_DURATION = "scan_duration";
	public static final String VARIABLE_INTER_SCAN_TIME = "inter_scan_time";
	public static final String VARIABLE_RESOLUTION = "resolution";
	public static final String VARIABLE_ACTUAL_SCAN_NUMBER = "actual_scan_number";
	public static final String VARIABLE_TOTAL_INTENSITY = "total_intensity";
	public static final String VARIABLE_MASS_RANGE_MIN = "mass_range_min";
	public static final String VARIABLE_MASS_RANGE_MAX = "mass_range_max";
	public static final String VARIABLE_TIME_RANGE_MIN = "time_range_min";
	public static final String VARIABLE_TIME_RANGE_MAX = "time_range_max";
	public static final String VARIABLE_SCAN_INDEX = "scan_index";
	public static final String VARIABLE_POINT_COUNT = "point_count";
	public static final String VARIABLE_FLAG_COUNT = "flag_count";
	public static final String VARIABLE_MASS_VALUES = "mass_values";
	public static final String VARIABLE_TIME_VALUES = "time_values";
	public static final String VARIABLE_INTENSITY_VALUES = "intensity_values";
	public static final String VARIABLE_INSTRUMENT_NAME = "instrument_name";
	public static final String VARIABLE_INSTRUMENT_ID = "instrument_id";
	public static final String VARIABLE_INSTRUMENT_MFR = "instrument_mfr";
	public static final String VARIABLE_INSTRUMENT_MODEL = "instrument_model";
	public static final String VARIABLE_INSTRUMENT_SERIAL_NO = "instrument_serial_no";
	public static final String VARIABLE_INSTRUMENT_SW_VERSION = "instrument_sw_version";
	public static final String VARIABLE_INSTRUMENT_FW_VERSION = "instrument_fw_version";
	public static final String VARIABLE_INSTRUMENT_OS_VERSION = "instrument_os_version";
	public static final String VARIABLE_INSTRUMENT_APP_VERSION = "instrument_app_version";
	public static final String VARIABLE_INSTRUMENT_COMMENTS = "instrument_comments";
	public static final String VARIABLE_ERROR_LOG = "error_log";
	public static final String ATTRIBUTE_DATASET_COMPLETENESS = "dataset_completeness";
	public static final String ATTRIBUTE_MS_TEMPLATE_REVISION = "ms_template_revision";
	public static final String ATTRIBUTE_NETCDF_REVISION = "netcdf_revision";
	public static final String ATTRIBUTE_LANGUAGES = "languages";
	public static final String ATTRIBUTE_DATASET_ORIGIN = "dataset_origin";
	public static final String ATTRIBUTE_NETCDF_FILE_DATE_TIME_STAMP = "netcdf_file_date_time_stamp";
	public static final String ATTRIBUTE_EXPERIMENT_TITLE = "experiment_title";
	public static final String ATTRIBUTE_EXPERIMENT_DATE_TIME_STAMP = "experiment_date_time_stamp";
	public static final String ATTRIBUTE_OPERATOR_NAME = "operator_name";
	public static final String ATTRIBUTE_EXTERNAL_FILE_REF_0 = "external_file_ref_0";
	public static final String ATTRIBUTE_EXPERIMENT_TYPE = "experiment_type";
	public static final String ATTRIBUTE_NUMBER_OF_TIMES_PROCESSED = "number_of_times_processed";
	public static final String ATTRIBUTE_NUMBER_OF_TIMES_CALIBRATED = "number_of_times_calibrated";
	public static final String ATTRIBUTE_SAMPLE_STATE = "sample_state";
	public static final String ATTRIBUTE_TEST_SEPARATION_TYPE = "test_separation_type";
	public static final String ATTRIBUTE_TEST_MS_INLET = "test_ms_inlet";
	public static final String ATTRIBUTE_TEST_IONIZATION_MODE = "test_ionization_mode";
	public static final String ATTRIBUTE_TEST_IONIZATION_POLARITY = "test_ionization_polarity";
	public static final String ATTRIBUTE_TEST_DETECTOR_TYPE = "test_detector_type";
	public static final String ATTRIBUTE_TEST_RESOLUTION_TYPE = "test_resolution_type";
	public static final String ATTRIBUTE_TEST_SCAN_FUNCTION = "test_scan_function";
	public static final String ATTRIBUTE_TEST_SCAN_DIRECTION = "test_scan_direction";
	public static final String ATTRIBUTE_TEST_SCAN_LAW = "test_scan_law";
	public static final String ATTRIBUTE_RAW_DATA_MASS_FORMAT = "raw_data_mass_format";
	public static final String ATTRIBUTE_RAW_DATA_TIME_FORMAT = "raw_data_time_format";
	public static final String ATTRIBUTE_RAW_DATA_INTENSITY_FORMAT = "raw_data_intensity_format";
	public static final String ATTRIBUTE_TOTAL_INTENSITY_UNITS = "total_intensity_units"; // early template drafts, e.g. Finnigan
	public static final String ATTRIBUTE_INTENSITY_AXIS_UNITS = "intensity_axis_units"; // early template drafts, e.g. Finnigan
	public static final String ATTRIBUTE_UNITS = "units";
	/*
	 * Library (*.CDF) specific dimensions and variables.
	 */
	public static final String VARIABLE_ENTRY_NAME = "entry_name";
	public static final String VARIABLE_ENTRY_NUMBER = "entry_number";
	public static final String VARIABLE_ENTRY_ID = "entry_id";
	public static final String VARIABLE_ENTRY_OTHER_INFORMATION = "entry_other_information";
	public static final String VARIABLE_CAS_NAME = "CAS_name";
	public static final String VARIABLE_CAS_NUMBER = "CAS_number";
	public static final String VARIABLE_CHEMICAL_FORMULA = "chemical_formula";
	public static final String VARIABLE_NOMINAL_MASS = "nominal_mass";
	public static final String VARIABLE_CHEMICAL_MASS = "chemical_mass";
	public static final String VARIABLE_ACCURATE_MASS = "accurate_mass";
	public static final String VARIABLE_SMILES = "smiles";
	public static final String VARIABLE_RETENTION_INDEX = "retention_index";
	public static final String VARIABLE_SOURCE_DATA_FILE_REFERENCE = "source_data_file_reference";
	/*
	 * The value of ATTRIBUTE_EXPERIMENT_TYPE which marks a spectral library
	 * instead of a chromatographic run.
	 */
	public static final String EXPERIMENT_TYPE_LIBRARY = "Library Mass Spectrum";
	public static final String EXPERIMENT_TYPE_CENTROIDED = "Centroided Mass Spectrum";
	public static final String EXPERIMENT_TYPE_CONTINUUM = "Continuum Mass Spectrum";
	/*
	 * Variable attributes which scale the stored raw values. The netCDF library
	 * does not apply them when a file is opened unenhanced.
	 */
	public static final String ATTRIBUTE_SCALE_FACTOR = "scale_factor";
	public static final String ATTRIBUTE_ADD_OFFSET = "add_offset";
	/*
	 * The AIA/ANDI null value, used for fields a vendor did not fill in.
	 */
	public static final double NULL_VALUE = -9999.0d;
}
