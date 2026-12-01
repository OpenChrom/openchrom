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
package net.openchrom.csd.converter.supplier.cdf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.time.Instant;

import org.eclipse.chemclipse.csd.model.core.IChromatogramCSD;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.TestMethodOrder;

import net.openchrom.csd.converter.supplier.cdf.converter.ChromatogramImportConverterCSD;
import net.openchrom.csd.converter.supplier.cdf.converter.FileContentMatcher;
import net.openchrom.csd.converter.supplier.cdf.converter.MagicNumberMatcher;

/**
 * LabSystems XChrom demonstration data (calibration standard Standard L1).
 * The run time length (431 s) is shorter than the acquired data,
 * so the retention times are taken from raw_data_retention.
 */
@TestInstance(Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DEMO_011_ITest {

	private IChromatogramCSD chromatogram;
	private File file;

	@Test
	@Order(1)
	public void testImport() {

		file = new File("testData/LabSystems/demo_011.cdf");
		ChromatogramImportConverterCSD importConverter = new ChromatogramImportConverterCSD();
		IProcessingInfo<IChromatogramCSD> processingInfo = importConverter.convert(file, new NullProgressMonitor());
		chromatogram = processingInfo.getProcessingResult();
		assertNotNull(chromatogram);
	}

	@Test
	public void testMatch() {

		MagicNumberMatcher magicNumberMatcher = new MagicNumberMatcher();
		assertTrue(magicNumberMatcher.checkFileFormat(file));

		FileContentMatcher fileContentMatcher = new FileContentMatcher();
		assertTrue(fileContentMatcher.checkFileFormat(file));
	}

	@Test
	public void testDate() {

		assertEquals(Instant.EPOCH, chromatogram.getDate().toInstant());
	}

	@Test
	public void testOperator() {

		assertEquals("", chromatogram.getOperator());
	}

	@Test
	public void testIntensityUnit() {

		assertEquals("mV", chromatogram.getIntensityUnit());
	}

	@Test
	public void testScans() {

		assertEquals(3800, chromatogram.getNumberOfScans());
		assertEquals(0, chromatogram.getScanDelay());
		assertEquals(160, chromatogram.getScanInterval());
		assertEquals(8.443834f, chromatogram.getScan(1).getTotalSignal(), 0);
		assertEquals(0, chromatogram.getScan(1).getRetentionTime());
		assertEquals(8.660318f, chromatogram.getScan(3800).getTotalSignal(), 0);
		assertEquals(607840, chromatogram.getScan(3800).getRetentionTime());
	}

	@Test
	public void testMaximum() {

		assertEquals(252.74664f, chromatogram.getScan(205).getTotalSignal(), 0);
		assertEquals(32640, chromatogram.getScan(205).getRetentionTime());
		assertEquals(205, chromatogram.getScanNumber(32640));
	}
}
