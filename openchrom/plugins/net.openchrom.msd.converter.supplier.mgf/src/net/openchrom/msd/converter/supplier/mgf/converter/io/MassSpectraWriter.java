/*******************************************************************************
 * Copyright (c) 2016, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Dr. Alexander Kerner - implementation
 *******************************************************************************/
package net.openchrom.msd.converter.supplier.mgf.converter.io;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collection;

import org.eclipse.chemclipse.converter.exceptions.FileIsNotWriteableException;
import org.eclipse.chemclipse.converter.l10n.ConverterMessages;
import org.eclipse.chemclipse.model.core.IChromatogramOverview;
import org.eclipse.chemclipse.msd.converter.io.AbstractMassSpectraWriter;
import org.eclipse.chemclipse.msd.model.core.IIon;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.msd.model.core.IScanMSD;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.SubMonitor;

public class MassSpectraWriter extends AbstractMassSpectraWriter {

	@Override
	public void write(File file, IMassSpectra massSpectra, boolean append, IProgressMonitor monitor) throws FileIsNotWriteableException, IOException {

		write(file, massSpectra.getList(), append, monitor);
	}

	public void write(File file, Collection<? extends IScanMSD> scans, boolean append, IProgressMonitor monitor) throws FileIsNotWriteableException, IOException {

		SubMonitor subMonitor = SubMonitor.convert(monitor, ConverterMessages.writeMassSpectra, scans.size());
		for(IScanMSD scan : scans) {
			write(file, scan, append, subMonitor.newChild(1));
		}
	}

	@Override
	public void write(File file, IScanMSD massSpectrum, boolean append, IProgressMonitor monitor) throws FileIsNotWriteableException, IOException {

		try (FileWriter fileWriter = new FileWriter(file, append)) {
			writeMassSpectrum(fileWriter, massSpectrum);
		}
	}

	private void writeMassSpectrum(FileWriter fileWriter, IScanMSD massSpectrum) throws IOException {

		fileWriter.write("BEGIN IONS");
		fileWriter.write(System.getProperty("line.separator"));
		fileWriter.write("TITLE=" + massSpectrum.getIdentifier());
		fileWriter.write(System.getProperty("line.separator"));
		fileWriter.write("RTINSECONDS=" + Double.toString(massSpectrum.getRetentionTime() / IChromatogramOverview.SECOND_CORRELATION_FACTOR));
		fileWriter.write(System.getProperty("line.separator"));
		fileWriter.write("SCANS=" + Integer.toString(massSpectrum.getScanNumber()));
		fileWriter.write(System.getProperty("line.separator"));
		for(IIon ion : massSpectrum.getIons()) {
			fileWriter.write(Double.toString(ion.getIon()));
			fileWriter.write(" ");
			fileWriter.write(Float.toString(ion.getAbundance()));
			fileWriter.write(System.getProperty("line.separator"));
		}
		fileWriter.write("END IONS");
		fileWriter.write(System.getProperty("line.separator"));
	}
}
