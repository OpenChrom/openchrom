/*******************************************************************************
 * Copyright (c) 2023, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Matthias Mailänder - initial API and implementation
 * Philip Wenig - refactored MS/MS support
 *******************************************************************************/
package net.openchrom.msd.converter.supplier.mgf.converter.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.chemclipse.model.core.IChromatogramOverview;
import org.eclipse.chemclipse.msd.converter.io.AbstractMassSpectraReader;
import org.eclipse.chemclipse.msd.model.core.IIon;
import org.eclipse.chemclipse.msd.model.core.IIonMSn;
import org.eclipse.chemclipse.msd.model.core.IIonTransition;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.msd.model.core.IStandaloneMassSpectrum;
import org.eclipse.chemclipse.msd.model.core.Polarity;
import org.eclipse.chemclipse.msd.model.implementation.Ion;
import org.eclipse.chemclipse.msd.model.implementation.IonMSn;
import org.eclipse.chemclipse.msd.model.implementation.IonTransition;
import org.eclipse.chemclipse.msd.model.implementation.MassSpectra;
import org.eclipse.chemclipse.msd.model.implementation.StandaloneMassSpectrum;
import org.eclipse.core.runtime.IProgressMonitor;

public class MassSpectraReader extends AbstractMassSpectraReader {

	private static final String BEGIN_IONS = "BEGIN IONS";
	private static final String END_IONS = "END IONS";

	private static final String TITLE = "TITLE=";

	private static final String FEATURE_ID = "FEATURE_ID=";
	private static final String FEATURE_FULL_ID = "FEATURE_FULL_ID=";
	private static final String FEATURELIST_FEATURE_ID = "FEATURELIST_FEATURE_ID=";
	private static final String FEATURE_MS1_HEIGHT = "FEATURE_MS1_HEIGHT=";

	private static final String MSLEVEL = "MSLEVEL=";
	private static final String RT_IN_SECONDS = "RTINSECONDS=";
	private static final String PEPMASS = "PEPMASS=";
	private static final String IONMODE = "IONMODE=";
	private static final String COLLISION_ENERGY = "COLLISION_ENERGY=";
	private static final String ISOLATION_WINDOW = "ISOLATION_WINDOW=";
	private static final String SCANS = "SCANS=";
	// TODO private static final String CHARGE = "CHARGE=";

	private static final Pattern ionPattern = Pattern.compile("(\\d+\\.\\d+) (\\d+\\.\\d+)(?: (\\d+))?");
	private static final Pattern peptidePattern = Pattern.compile("(\\d+\\.\\d+)(?: (\\d+\\\\.\\d+))?");

	@Override
	public IMassSpectra read(File file, IProgressMonitor monitor) throws IOException {

		IMassSpectra massSpectra = new MassSpectra();
		try (FileReader fileReader = new FileReader(file)) {
			try (BufferedReader bufferedReader = new BufferedReader(fileReader)) {
				String line = null;
				IStandaloneMassSpectrum massSpectrum = null;
				double collisionEnergy = 0;
				double isolationWindow = 0;
				while((line = bufferedReader.readLine()) != null) {
					if(monitor.isCanceled()) {
						return massSpectra;
					}
					if(line.equals(BEGIN_IONS)) {
						massSpectrum = new StandaloneMassSpectrum();
						massSpectrum.setFile(file);
						collisionEnergy = 0;
						isolationWindow = 0;
					}
					if(line.startsWith(TITLE)) {
						massSpectrum.setIdentifier(line.replace(TITLE, "").trim());
					}

					if(line.startsWith(FEATURE_ID)) {
						massSpectrum.setIdentifier(line.replace(FEATURE_ID, "").trim());
					}
					if(line.startsWith(FEATURE_FULL_ID)) {
						massSpectrum.setSampleName(line.replace(FEATURE_FULL_ID, "").trim());
					}
					if(line.startsWith(FEATURELIST_FEATURE_ID)) {
						massSpectrum.setDescription(line.replace(FEATURELIST_FEATURE_ID, "").trim());
					}
					if(line.startsWith(FEATURE_MS1_HEIGHT)) {
						massSpectrum.setPrecursorBasePeak(Double.parseDouble(line.replace(FEATURE_MS1_HEIGHT, "").trim()));
					}

					if(line.startsWith(MSLEVEL)) {
						massSpectrum.setMassSpectrometer(Short.parseShort(line.replace(MSLEVEL, "").trim()));
					}

					if(line.startsWith(RT_IN_SECONDS)) {
						String retentionTimeSeconds = line.replace(RT_IN_SECONDS, "").trim();
						int rt = Math.round(Float.parseFloat(retentionTimeSeconds) * (float)IChromatogramOverview.SECOND_CORRELATION_FACTOR);
						massSpectrum.setRetentionTime(rt);
					}

					if(line.startsWith(PEPMASS)) {
						String peptideMass = line.replace(PEPMASS, "").trim();
						boolean startsWithNumber = Pattern.matches("^\\d.*", peptideMass);
						if(startsWithNumber) {
							Matcher matcher = peptidePattern.matcher(peptideMass);
							if(matcher.find()) {
								double precursorIon = Double.parseDouble(matcher.group(1));
								massSpectrum.setPrecursorIon(precursorIon);
							}
						}
					}

					if(line.startsWith(IONMODE)) {
						String ionMode = line.replace(IONMODE, "").trim();
						if("POSITIVE".equals(ionMode)) {
							massSpectrum.setPolarity(Polarity.POSITIVE);
						} else if("NEGATIVE".equals(ionMode)) {
							massSpectrum.setPolarity(Polarity.NEGATIVE);
						}
					}

					if(line.startsWith(COLLISION_ENERGY)) {
						collisionEnergy = parseCollisionEnergy(line.replace(COLLISION_ENERGY, ""));
					}
					if(line.startsWith(ISOLATION_WINDOW)) {
						isolationWindow = Double.parseDouble(line.replace(ISOLATION_WINDOW, "").trim());
					}
					if(line.startsWith(SCANS)) {
						// other tools write ranges like 1-5 or F1:123
						try {
							massSpectrum.setScanNumber(Integer.parseInt(line.replace(SCANS, "").trim()));
						} catch(NumberFormatException e) {
							// not a single scan number
						}
					}

					boolean startsWithNumber = Pattern.matches("^\\d.*", line);
					if(startsWithNumber) {
						Matcher matcher = ionPattern.matcher(line);
						if(matcher.find()) {
							String mass = matcher.group(1);
							String intensity = matcher.group(2);
							// TODO: String charge = matcher.group(3);
							double mz = Double.parseDouble(mass);
							float abundance = Float.parseFloat(intensity);
							double precursorIon = massSpectrum.getPrecursorIon();
							if(massSpectrum.getMassSpectrometer() >= 2 && precursorIon > 0) {
								double halfWindow = isolationWindow / 2.0d;
								IIonTransition ionTransition = new IonTransition(precursorIon - halfWindow, precursorIon + halfWindow, mz, mz, collisionEnergy, 1, 1, 0);
								IIonMSn ionMSn = new IonMSn(mz, abundance, ionTransition);
								massSpectrum.addIon(ionMSn);
							} else {
								IIon ion = new Ion(mz, abundance);
								massSpectrum.addIon(ion);
							}
						}
					}
					if(line.equals(END_IONS)) {
						massSpectra.addMassSpectrum(massSpectrum);
					}
				}
			}
		}
		return massSpectra;
	}

	private static double parseCollisionEnergy(String value) {

		/*
		 * e.g. "35.0", "[35.0]" or stepped "[20.0, 35.0, 50.0]"
		 * A transition holds a single value, so take the first one.
		 */
		String[] energies = value.replace("[", "").replace("]", "").split(",");
		try {
			return Double.parseDouble(energies[0].trim());
		} catch(NumberFormatException e) {
			return 0;
		}
	}
}