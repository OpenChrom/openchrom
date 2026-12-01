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
package net.openchrom.wsd.converter.supplier.cdf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.wsd.model.core.IChromatogramWSD;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import net.openchrom.wsd.converter.supplier.cdf.converter.ChromatogramImportConverterWSD;
import net.openchrom.wsd.converter.supplier.cdf.converter.FileContentMatcher;
import net.openchrom.wsd.converter.supplier.cdf.converter.MagicNumberMatcher;

@TestInstance(Lifecycle.PER_CLASS)
public class WAT0004_ITest {

	private IChromatogramWSD chromatogram;
	private File file;

	@BeforeAll
	public void setUp() {

		file = new File("testData/Waters/wat0004.cdf");
		ChromatogramImportConverterWSD importConverter = new ChromatogramImportConverterWSD();
		IProcessingInfo<IChromatogramWSD> processingInfo = importConverter.convert(file, new NullProgressMonitor());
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
	public void testScans() {

		assertEquals(294, chromatogram.getNumberOfScans());
		assertEquals(0.0052328133f, chromatogram.getScan(147).getTotalSignal(), 0);
		assertEquals(6500, chromatogram.getScan(1).getRetentionTime());
		assertEquals(299793, chromatogram.getScan(294).getRetentionTime());
	}

	@Test
	public void testIntensityUnit() {

		assertEquals("AU", chromatogram.getIntensityUnit());
	}

	@Test
	public void testPeaks() {

		assertEquals("Uracil", chromatogram.getScan(120).getTargets().iterator().next().getLibraryInformation().getName());
		assertEquals("Ethylparaben", chromatogram.getScan(189).getTargets().iterator().next().getLibraryInformation().getName());
		assertEquals("Propylparaben", chromatogram.getScan(231).getTargets().iterator().next().getLibraryInformation().getName());
	}
}
