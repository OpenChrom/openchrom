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
package net.openchrom.fsd.converter.supplier.gaml.converter;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

import org.eclipse.chemclipse.converter.exceptions.UnknownVersionException;
import org.eclipse.chemclipse.fsd.converter.core.AbstractScan3DImportConverter;
import org.eclipse.chemclipse.fsd.model.core.ISpectrumFSD;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.processing.core.ProcessingInfo;
import org.eclipse.core.runtime.IProgressMonitor;

import net.openchrom.fsd.converter.supplier.gaml.io.Scan3DReaderVersion100;
import net.openchrom.fsd.converter.supplier.gaml.io.Scan3DReaderVersion110;
import net.openchrom.fsd.converter.supplier.gaml.io.Scan3DReaderVersion120;
import net.openchrom.xxd.converter.supplier.gaml.io.Reader100;
import net.openchrom.xxd.converter.supplier.gaml.io.Reader110;
import net.openchrom.xxd.converter.supplier.gaml.io.Reader120;

public class Scan3DImportConverter extends AbstractScan3DImportConverter {

	private static final Logger logger = Logger.getLogger(Scan3DImportConverter.class);

	@Override
	public IProcessingInfo<List<ISpectrumFSD>> convert(File file, IProgressMonitor monitor) {

		IProcessingInfo<List<ISpectrumFSD>> processingInfo = new ProcessingInfo<>();
		try {
			final FileReader fileReader = new FileReader(file);
			final char[] charBuffer = new char[100];
			fileReader.read(charBuffer);
			fileReader.close();

			final String header = new String(charBuffer);
			List<ISpectrumFSD> spectra;
			if(header.contains(Reader100.VERSION)) {
				spectra = new Scan3DReaderVersion100().read(file);
			} else if(header.contains(Reader110.VERSION)) {
				spectra = new Scan3DReaderVersion110().read(file);
			} else if(header.contains(Reader120.VERSION)) {
				spectra = new Scan3DReaderVersion120().read(file);
			} else {
				throw new UnknownVersionException();
			}
			if(spectra.isEmpty()) {
				processingInfo.addErrorMessage("GAML Spectroscopy", "No spectra found in file.");
			} else {
				processingInfo.setProcessingResult(spectra);
			}
		} catch(IOException e) {
			processingInfo.addErrorMessage("GAML Spectroscopy", "Could not import file.");
			logger.error(e);
		}
		return processingInfo;
	}
}
