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

@TestInstance(Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class HP2D_ITest {

	private IChromatogramCSD chromatogram;
	private File file;

	@Test
	@Order(1)
	public void testImport() {

		file = new File("testData/Hewlett-Packard/hp2d.cdf");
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
	public void testOperator() {

		assertEquals("", chromatogram.getOperator());
	}

	@Test
	public void testIntensityUnit() {

		assertEquals("", chromatogram.getIntensityUnit());
	}

	@Test
	public void testScans() {

		assertEquals(4000, chromatogram.getNumberOfScans());
		assertEquals(0, chromatogram.getScanDelay());
		assertEquals(100, chromatogram.getScanInterval());
		assertEquals(19f, chromatogram.getScan(1).getTotalSignal(), 0);
		assertEquals(1.066667E8f, chromatogram.getScan(90).getTotalSignal(), 0);
		assertEquals(31f, chromatogram.getScan(2000).getTotalSignal(), 0);
		assertEquals(8f, chromatogram.getScan(4000).getTotalSignal(), 0);
		assertEquals(399900, chromatogram.getScan(4000).getRetentionTime());
	}
}
