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
package net.openchrom.fsd.converter.supplier.gaml.fragment.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.List;

import org.eclipse.chemclipse.fsd.model.core.ISignalFSD;
import org.eclipse.chemclipse.fsd.model.core.ISpectrumFSD;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.TestMethodOrder;

import net.openchrom.fsd.converter.supplier.gaml.converter.FileContentMatcherSpectrum;
import net.openchrom.fsd.converter.supplier.gaml.converter.FileContentMatcherSpectrum3D;
import net.openchrom.fsd.converter.supplier.gaml.converter.Scan3DImportConverter;

@TestInstance(Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TS_AB2_3D_ITest {

	private final File file = new File("testData/files/import/TS_AB2_3D.gaml");
	private List<ISpectrumFSD> spectra;

	@Test
	@Order(1)
	public void testImport() {

		Scan3DImportConverter importConverter = new Scan3DImportConverter();
		IProcessingInfo<List<ISpectrumFSD>> processingInfo = importConverter.convert(file, new NullProgressMonitor());
		assertFalse(processingInfo.hasErrorMessages());
		spectra = processingInfo.getProcessingResult();
		assertNotNull(spectra);
	}

	@Test
	public void testContentMatcher() {

		assertTrue(new FileContentMatcherSpectrum3D().checkFileFormat(file));
		assertFalse(new FileContentMatcherSpectrum().checkFileFormat(file));
		File emissionScan = new File("testData/files/import/TS_AB2_FLSCAN.gaml");
		assertTrue(new FileContentMatcherSpectrum().checkFileFormat(emissionScan));
		assertFalse(new FileContentMatcherSpectrum3D().checkFileFormat(emissionScan));
	}

	@Test
	public void testSpectra() {

		assertEquals(41, spectra.size());
		for(ISpectrumFSD spectrum : spectra) {
			assertEquals(1, spectrum.getExcitation().size());
			assertEquals(201, spectrum.getEmission().size());
			assertEquals(300f, spectrum.getEmission().first().getWavelength());
			assertEquals(500f, spectrum.getEmission().last().getWavelength());
		}
	}

	@Test
	public void testExcitation() {

		assertEquals(200f, spectra.get(0).getExcitation().first().getWavelength());
		assertEquals(205f, spectra.get(1).getExcitation().first().getWavelength());
		assertEquals(400f, spectra.get(40).getExcitation().first().getWavelength());
	}

	@Test
	public void testEmission() {

		ISpectrumFSD first = spectra.get(0);
		assertEquals(0.02532958984375, first.getEmission().first().getIntensity());
		assertEquals(0.0299072265625, maxIntensity(first));
		ISpectrumFSD last = spectra.get(40);
		assertEquals(0.02655029296875, last.getEmission().first().getIntensity());
		assertEquals(1.8048095703125, maxIntensity(last));
	}

	@Test
	public void testHeader() {

		assertEquals("3D Ex/Em Matrix, scan rate 50nm/sec (4sec/trace), 40 traces/200sec ", spectra.get(0).getDataName());
	}

	private static double maxIntensity(ISpectrumFSD spectrum) {

		return spectrum.getEmission().stream().mapToDouble(ISignalFSD::getIntensity).max().orElse(0);
	}
}
