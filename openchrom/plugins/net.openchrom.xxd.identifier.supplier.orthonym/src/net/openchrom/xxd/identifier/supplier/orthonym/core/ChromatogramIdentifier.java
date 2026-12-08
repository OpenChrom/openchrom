/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 *
 * SPDX-License-Identifier: MIT
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 *******************************************************************************/
package net.openchrom.xxd.identifier.supplier.orthonym.core;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.chemclipse.chromatogram.xxd.identifier.chromatogram.AbstractChromatogramIdentifier;
import org.eclipse.chemclipse.chromatogram.xxd.identifier.settings.IChromatogramIdentifierSettings;
import org.eclipse.chemclipse.model.core.IChromatogram;
import org.eclipse.chemclipse.model.core.IPeak;
import org.eclipse.chemclipse.model.core.IScan;
import org.eclipse.chemclipse.model.core.ITargetSupplier;
import org.eclipse.chemclipse.model.identifier.IIdentificationTarget;
import org.eclipse.chemclipse.model.identifier.ILibraryInformation;
import org.eclipse.chemclipse.model.selection.IChromatogramSelection;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.IProgressMonitor;

import net.openchrom.xxd.identifier.supplier.orthonym.model.Orthonym;
import net.openchrom.xxd.identifier.supplier.orthonym.model.OrthonymResult;
import net.openchrom.xxd.identifier.supplier.orthonym.model.SourceOption;
import net.openchrom.xxd.identifier.supplier.orthonym.settings.IdentifierSettings;

public class ChromatogramIdentifier extends AbstractChromatogramIdentifier {

	private final Orthonym orthonym = new Orthonym();

	@Override
	public IProcessingInfo<?> identify(IChromatogramSelection chromatogramSelection, IChromatogramIdentifierSettings chromatogramIdentifierSettings, IProgressMonitor monitor) {

		IProcessingInfo<?> processingInfo = validate(chromatogramSelection, chromatogramIdentifierSettings);
		if(!processingInfo.hasErrorMessages()) {
			if(chromatogramIdentifierSettings instanceof IdentifierSettings identifierSettings) {
				/*
				 * Settings / Range
				 */
				IChromatogram chromatogram = chromatogramSelection.getChromatogram();
				int startScan = chromatogram.getScanNumber(chromatogramSelection.getStartRetentionTime());
				int stopScan = chromatogram.getScanNumber(chromatogramSelection.getStopRetentionTime());
				/*
				 * Scans
				 */
				for(int scan = startScan; scan <= stopScan; scan++) {
					IScan supplierScan = chromatogram.getScan(scan);
					if(!supplierScan.getTargets().isEmpty()) {
						calculateIupacNames(supplierScan, identifierSettings);
					}
				}
				/*
				 * Peaks
				 */
				for(IPeak peak : chromatogramSelection.getChromatogram().getPeaks(chromatogramSelection)) {
					calculateIupacNames(peak, identifierSettings);
				}
			}
		}

		return processingInfo;
	}

	@Override
	public IProcessingInfo<?> identify(IChromatogramSelection chromatogramSelection, IProgressMonitor monitor) {

		IdentifierSettings identifierSettings = new IdentifierSettings();
		return identify(chromatogramSelection, identifierSettings, monitor);
	}

	private void calculateIupacNames(ITargetSupplier targetSupplier, IdentifierSettings identifierSettings) {

		List<IIdentificationTarget> targetsToDelete = new ArrayList<>();
		for(IIdentificationTarget identificationTarget : targetSupplier.getTargets()) {
			boolean success = false;
			ILibraryInformation libraryInformation = identificationTarget.getLibraryInformation();
			String smiles = libraryInformation.getSmiles();
			if(smiles != null && !smiles.isBlank()) {
				/*
				 * Only verified names are used. If the engine declines,
				 * the library name stays untouched.
				 */
				if(isProcess(libraryInformation, identifierSettings)) {
					OrthonymResult result = orthonym.getName(smiles);
					if(result.isVerified()) {
						String iupacName = result.getName();
						libraryInformation.setName(iupacName);
						success = true;
					}
				}
			}
			/*
			 * Collect target to delete?
			 */
			if(!success) {
				if(identifierSettings.isDeleteTargetsRejected()) {
					targetsToDelete.add(identificationTarget);
				}
			}
		}
		/*
		 * Delete unverified targets
		 */
		if(!targetsToDelete.isEmpty()) {
			targetSupplier.getTargets().removeAll(targetsToDelete);
		}
	}

	private boolean isProcess(ILibraryInformation libraryInformation, IdentifierSettings identifierSettings) {

		boolean process = true;
		SourceOption sourceOption = identifierSettings.getSourceOption();
		switch(sourceOption) {
			case NAME:
				String name = identifierSettings.getSourceValue();
				if(!name.isBlank()) {
					process = name.equals(libraryInformation.getName());
				}
				break;
			case CONTRIBUTOR:
				String contributor = identifierSettings.getSourceValue();
				if(!contributor.isBlank()) {
					process = contributor.equals(libraryInformation.getContributor());
				}
				break;
			default:
				break;
		}

		return process;
	}
}