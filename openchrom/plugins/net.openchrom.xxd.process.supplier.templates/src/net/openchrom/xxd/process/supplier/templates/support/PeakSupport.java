/*******************************************************************************
 * Copyright (c) 2019, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Christoph Läubrich - use retention time range interface
 *******************************************************************************/
package net.openchrom.xxd.process.supplier.templates.support;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.eclipse.chemclipse.chromatogram.csd.peak.detector.supplier.firstderivative.core.PeakDetectorCSD;
import org.eclipse.chemclipse.chromatogram.csd.peak.detector.supplier.firstderivative.settings.PeakDetectorSettingsCSD;
import org.eclipse.chemclipse.chromatogram.peak.detector.model.Threshold;
import org.eclipse.chemclipse.chromatogram.xxd.edit.supplier.snip.core.BaselineDetector;
import org.eclipse.chemclipse.chromatogram.xxd.edit.supplier.snip.settings.BaselineDetectorSettings;
import org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.savitzkygolay.core.ChromatogramFilterCSD;
import org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.savitzkygolay.settings.ChromatogramFilterSettings;
import org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.scan.core.FilterScanDensity;
import org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.scan.settings.FilterSettingsScanDensity;
import org.eclipse.chemclipse.chromatogram.xxd.integrator.supplier.trapezoid.core.PeakIntegrator;
import org.eclipse.chemclipse.chromatogram.xxd.integrator.supplier.trapezoid.settings.PeakIntegrationSettings;
import org.eclipse.chemclipse.csd.model.core.IChromatogramCSD;
import org.eclipse.chemclipse.csd.model.core.IChromatogramPeakCSD;
import org.eclipse.chemclipse.csd.model.core.IPeakCSD;
import org.eclipse.chemclipse.csd.model.core.IScanCSD;
import org.eclipse.chemclipse.csd.model.core.selection.ChromatogramSelectionCSD;
import org.eclipse.chemclipse.csd.model.core.selection.IChromatogramSelectionCSD;
import org.eclipse.chemclipse.csd.model.core.support.PeakBuilderCSD;
import org.eclipse.chemclipse.csd.model.implementation.ChromatogramCSD;
import org.eclipse.chemclipse.csd.model.implementation.ScanCSD;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.model.core.IChromatogram;
import org.eclipse.chemclipse.model.core.IChromatogramPeak;
import org.eclipse.chemclipse.model.core.IPeak;
import org.eclipse.chemclipse.model.core.IPeakModel;
import org.eclipse.chemclipse.model.core.IScan;
import org.eclipse.chemclipse.model.core.MarkedTraceModus;
import org.eclipse.chemclipse.model.core.support.HeaderField;
import org.eclipse.chemclipse.model.exceptions.PeakException;
import org.eclipse.chemclipse.model.identifier.IIdentificationTarget;
import org.eclipse.chemclipse.model.identifier.ILibraryInformation;
import org.eclipse.chemclipse.model.support.ChromatogramSupport;
import org.eclipse.chemclipse.model.support.IScanRange;
import org.eclipse.chemclipse.model.support.RetentionIndexMap;
import org.eclipse.chemclipse.model.support.RetentionIndexMath;
import org.eclipse.chemclipse.model.support.ScanRange;
import org.eclipse.chemclipse.msd.model.core.IChromatogramMSD;
import org.eclipse.chemclipse.msd.model.core.IChromatogramPeakMSD;
import org.eclipse.chemclipse.msd.model.core.IIon;
import org.eclipse.chemclipse.msd.model.core.IPeakMSD;
import org.eclipse.chemclipse.msd.model.core.IScanMSD;
import org.eclipse.chemclipse.msd.model.core.support.PeakBuilderMSD;
import org.eclipse.chemclipse.msd.model.implementation.ChromatogramMSD;
import org.eclipse.chemclipse.msd.model.implementation.ChromatogramPeakMSD;
import org.eclipse.chemclipse.msd.model.implementation.RegularMassSpectrum;
import org.eclipse.chemclipse.msd.model.support.CondenseOption;
import org.eclipse.chemclipse.msd.model.support.HighResolutionSupport;
import org.eclipse.chemclipse.msd.model.support.TandemDataSupport;
import org.eclipse.chemclipse.msd.model.xic.IExtractedIonSignal;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.processing.core.ProcessingInfo;
import org.eclipse.chemclipse.support.traces.DetectorType;
import org.eclipse.chemclipse.support.traces.ITrace;
import org.eclipse.chemclipse.support.traces.TraceFactory;
import org.eclipse.chemclipse.support.traces.TraceGeneric;
import org.eclipse.chemclipse.support.traces.TraceHighResMSD;
import org.eclipse.chemclipse.support.traces.TraceHighResWSD;
import org.eclipse.chemclipse.support.traces.TraceTandemMSD;
import org.eclipse.chemclipse.vsd.model.core.IChromatogramVSD;
import org.eclipse.chemclipse.wsd.model.core.IChromatogramPeakWSD;
import org.eclipse.chemclipse.wsd.model.core.IChromatogramWSD;
import org.eclipse.chemclipse.wsd.model.core.IPeakWSD;
import org.eclipse.chemclipse.wsd.model.core.IScanWSD;
import org.eclipse.chemclipse.wsd.model.core.implementation.ScanSignalWSD;
import org.eclipse.chemclipse.wsd.model.core.support.PeakBuilderWSD;
import org.eclipse.chemclipse.wsd.model.xwc.IExtractedWavelengthSignal;
import org.eclipse.core.runtime.NullProgressMonitor;

import net.openchrom.xxd.process.supplier.templates.model.AbstractSetting;
import net.openchrom.xxd.process.supplier.templates.model.DefaultSetting;
import net.openchrom.xxd.process.supplier.templates.model.IntensityRange;
import net.openchrom.xxd.process.supplier.templates.model.PeakSelectionChoice;
import net.openchrom.xxd.process.supplier.templates.model.PeakSelectionCriterion;
import net.openchrom.xxd.process.supplier.templates.model.PositionDirective;
import net.openchrom.xxd.process.supplier.templates.model.RetentionTimeRange;
import net.openchrom.xxd.process.supplier.templates.settings.PeakDetectorSettings;

public class PeakSupport {

	private static final Logger logger = Logger.getLogger(PeakSupport.class);
	/*
	 * 2 minutes, see trimEmptyBorders(...): SNIP 175 iterations at 5 scans/s ~ 35 seconds.
	 */
	private static final int TRIM_PADDING_RETENTION_TIME = 120000;
	/*
	 * Map by instance, not by IChromatogram#hashCode().
	 * The hash code only covers the number of scans and the start/stop retention time.
	 * Hence, all trace reference chromatograms (e.g. 107 > 91.0 @20, 121 > 91.0 @15)
	 * extracted with the full time range share the same hash code and the cached
	 * peaks of the first trace would be used for all other traces.
	 */
	private Map<IChromatogram, Map<String, List<IPeak>>> chromatogramPeakMap = new IdentityHashMap<>();

	public static int getStartScan(IChromatogram chromatogram, int retentionTime) {

		int startScan = chromatogram.getScanNumber(retentionTime);
		if(startScan <= 0) {
			startScan = 1;
		}
		return startScan;
	}

	public static int getStopScan(IChromatogram chromatogram, int retentionTime) {

		int stopScan = chromatogram.getScanNumber(retentionTime);
		if(stopScan > chromatogram.getNumberOfScans()) {
			stopScan = chromatogram.getNumberOfScans();
		}
		return stopScan;
	}

	public static void addPeak(IChromatogram chromatogram, IPeak peak) {

		if(chromatogram instanceof IChromatogramMSD chromatogramMSD && peak instanceof IChromatogramPeakMSD peakMSD) {
			chromatogramMSD.getPeaks().add(peakMSD);
		} else if(chromatogram instanceof IChromatogramCSD chromatogramCSD && peak instanceof IChromatogramPeakCSD peakCSD) {
			chromatogramCSD.getPeaks().add(peakCSD);
		} else if(chromatogram instanceof IChromatogramWSD chromatogramWSD && peak instanceof IChromatogramPeakWSD peakWSD) {
			chromatogramWSD.getPeaks().add(peakWSD);
		} else if(chromatogram instanceof IChromatogramVSD) {
		}
	}

	/**
	 * Clears the peak list chromatogram
	 * optimization cache.
	 */
	public void clearCache() {

		chromatogramPeakMap.clear();
	}

	public boolean isPeakRelevant(IPeak peak, String traces) {

		boolean isPeakRelevant = false;
		if(traces != null && peak != null) {
			/*
			 * In case if CSD or if the traces are empty, TIC is assumed.
			 */
			if(peak instanceof IPeakCSD || traces.isEmpty()) {
				isPeakRelevant = true;
			} else {
				if(peak instanceof IPeakMSD peakMSD) {
					/*
					 * MSD
					 */
					isPeakRelevant = true;
					IScanMSD scanMSD = peakMSD.getPeakModel().getPeakMassSpectrum();
					IExtractedIonSignal extractedIonSignal = scanMSD.getExtractedIonSignal();
					Set<Integer> traceSet = getTraceSet(traces); // TODO
					exitloop:
					for(int trace : traceSet) {
						float abundance = extractedIonSignal.getAbundance(trace);
						if(abundance == 0) {
							isPeakRelevant = false;
							break exitloop;
						}
					}
				} else if(peak instanceof IPeakWSD peakWSD) {
					/*
					 * WSD
					 */
					isPeakRelevant = true;
					IScan scan = peakWSD.getPeakModel().getPeakMaximum();
					if(scan instanceof IScanWSD scanWSD) {
						/*
						 * Each trace (rastered or high resolution range) must
						 * contribute at least one wavelength with a signal.
						 */
						IExtractedWavelengthSignal extractedWavelengthSignal = scanWSD.getExtractedWavelengthSignal();
						exitloop:
						for(Set<Integer> wavelengths : getWavelengthGroups(traces)) {
							boolean hasSignal = false;
							for(int wavelength : wavelengths) {
								if(extractedWavelengthSignal.getAbundance(wavelength) > 0) {
									hasSignal = true;
									break;
								}
							}
							if(!hasSignal) {
								isPeakRelevant = false;
								break exitloop;
							}
						}
					}
				}
			}
		}

		return isPeakRelevant;
	}

	public RetentionTimeRange getRetentionTimeRange(List<? extends IPeak> peaks, AbstractSetting setting, String positionRelativePeakName, RetentionIndexMap retentionIndexMap) {

		/*
		 * Retention Time (milliseconds)
		 */
		int startRetentionTime = 0;
		int stopRetentionTime = 0;

		if(!positionRelativePeakName.isEmpty()) {
			/*
			 * Position via Reference
			 */
			IPeak peak = getReferencePeak(peaks, positionRelativePeakName);
			if(peak != null) {
				/*
				 * If a reference identifier is set, the retention time range
				 * is adjusted dynamically by the position of the given peak.
				 * The start / stop retention could be also negative.
				 * This allows to address peaks that are in time before the marker peak.
				 * ---
				 * Positive
				 * REF ... (start ~ stop)
				 * ---
				 * Negative
				 * (start ~ stop) ... REF
				 */
				IPeakModel peakModel = peak.getPeakModel();
				int startRetentionTimePeak = peakModel.getStartRetentionTime();
				int stopRetentionTimePeak = peakModel.getStopRetentionTime();

				if(isUseRetentionIndex(setting)) {
					/*
					 * The position is based on retention index.
					 * Hence, the retention index of the reference peak must be retrieved first.
					 * Then the RI based correction must be applied and converted back
					 * to the retention time in milliseconds
					 */
					float retentionIndexStart = retentionIndexMap.getRetentionIndex(startRetentionTimePeak);
					if(retentionIndexStart != RetentionIndexMath.RETENTION_INDEX_MISSING) {
						float retentionIndexStop = retentionIndexMap.getRetentionIndex(stopRetentionTimePeak);
						if(retentionIndexStop != RetentionIndexMath.RETENTION_INDEX_MISSING) {
							/*
							 * RI
							 */
							retentionIndexStart += setting.getPositionStart();
							retentionIndexStop += setting.getPositionStop();
							/*
							 * Position
							 */
							DefaultSetting defaultSetting = new DefaultSetting();
							defaultSetting.setPositionDirective(PositionDirective.RETENTION_INDEX);
							defaultSetting.setPositionStart(retentionIndexStart);
							defaultSetting.setPositionStop(retentionIndexStop);
							startRetentionTime = defaultSetting.getRetentionTimeStart(retentionIndexMap);
							stopRetentionTime = defaultSetting.getRetentionTimeStop(retentionIndexMap);
						}
					}
				} else {
					/*
					 * The position is based on retention time (minutes or milliseconds).
					 * Hence, the correction can be applied directly.
					 */
					startRetentionTime = setting.getRetentionTimeStart(retentionIndexMap) + startRetentionTimePeak;
					stopRetentionTime = setting.getRetentionTimeStop(retentionIndexMap) + stopRetentionTimePeak;
				}
			}
		} else {
			/*
			 * Position Direct
			 */
			startRetentionTime = setting.getRetentionTimeStart(retentionIndexMap);
			stopRetentionTime = setting.getRetentionTimeStop(retentionIndexMap);
		}

		return new RetentionTimeRange(startRetentionTime, stopRetentionTime);
	}

	public IChromatogramPeak extractPeakByRetentionTime(IChromatogram chromatogram, int startRetentionTime, int stopRetentionTime, boolean includeBackground, boolean optimizeRange, String traces, boolean autoAdjustScanRange, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice) {

		int startScan = getStartScan(chromatogram, startRetentionTime);
		int stopScan = getStopScan(chromatogram, stopRetentionTime);
		return extractPeakByScanRange(chromatogram, startScan, stopScan, includeBackground, optimizeRange, traces, autoAdjustScanRange, peakSelectionCriterion, peakSelectionChoice);
	}

	public IPeak extractPeakByRetentionTime(IChromatogram chromatogram, int startRetentionTime, int stopRetentionTime, float startIntensity, float stopIntensity, String traces, boolean autoAdjustScanRange, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice) {

		int startScan = getStartScan(chromatogram, startRetentionTime);
		int stopScan = getStopScan(chromatogram, stopRetentionTime);
		return extractPeakByScanRange(chromatogram, startScan, stopScan, startIntensity, stopIntensity, traces, autoAdjustScanRange, peakSelectionCriterion, peakSelectionChoice);
	}

	public IChromatogramPeak extractPeakByScanRange(IChromatogram chromatogram, int startScan, int stopScan, boolean includeBackground, boolean optimizeRange, String traces, boolean autoAdjustScanRange, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice) {

		/*
		 * On purpose: intensityRange is null.
		 * No support for MM or CB modus.
		 */
		IScanRange scanRange = optimizeRange && !isTandemMS(traces) ? optimizeRange(chromatogram, startScan, stopScan, traces) : new ScanRange(startScan, stopScan);
		IntensityRange intensityRange = null;
		return extractPeakByScanRange(chromatogram, scanRange, intensityRange, includeBackground, traces, autoAdjustScanRange, peakSelectionCriterion, peakSelectionChoice);
	}

	public IChromatogramPeak extractPeakByScanRange(IChromatogram chromatogram, int startScan, int stopScan, float startIntensity, float stopIntensity, String traces, boolean autoAdjustScanRange, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice) {

		/*
		 * On purpose: no optimization of the peak range
		 * Support for MM or CB modus.
		 */
		IScanRange scanRange = new ScanRange(startScan, stopScan);
		IntensityRange intensityRange = new IntensityRange(startIntensity, stopIntensity);
		return extractPeakByScanRange(chromatogram, scanRange, intensityRange, false, traces, autoAdjustScanRange, peakSelectionCriterion, peakSelectionChoice);
	}

	private IChromatogramPeak extractPeakByScanRange(IChromatogram chromatogram, IScanRange scanRange, IntensityRange intensityRange, boolean includeBackground, String traces, boolean autoAdjustScanRange, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice) {

		IChromatogramPeak peak = null;
		/*
		 * Template
		 */
		int startScan = scanRange.getStartScan();
		int stopScan = scanRange.getStopScan();
		if(startScan > 0 && startScan < stopScan) {
			try {
				if(chromatogram instanceof IChromatogramCSD chromatogramCSD) {
					peak = extractChromatogramPeakCSD(chromatogramCSD, scanRange, intensityRange, includeBackground, autoAdjustScanRange, peakSelectionCriterion, peakSelectionChoice);
				} else if(chromatogram instanceof IChromatogramMSD chromatogramMSD) {
					peak = extractChromatogramPeakMSD(chromatogramMSD, scanRange, traces, intensityRange, includeBackground, autoAdjustScanRange, peakSelectionCriterion, peakSelectionChoice);
				} else if(chromatogram instanceof IChromatogramWSD chromatogramWSD) {
					peak = extractChromatogramPeakWSD(chromatogramWSD, scanRange, traces, intensityRange, includeBackground, autoAdjustScanRange, peakSelectionCriterion, peakSelectionChoice);
				} else if(chromatogram instanceof IChromatogramVSD) {
				}
			} catch(PeakException e) {
				logger.warn(e.getMessage());
			}
		}
		/*
		 * Detector Description
		 */
		if(peak != null) {
			peak.setDetectorDescription(PeakDetectorSettings.DETECTOR_DESCRIPTION);
		}
		return peak;
	}

	private IScanRange getScanRangeOptimizedByPeakDetector(IChromatogram chromatogram, IScanRange scanRange, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice, String traces, boolean autoAdjustScanRange) {

		/*
		 * Try to optimize the used scan range by using the first derivative detector.
		 */
		if(autoAdjustScanRange) {
			return getScanRangeOptimizedByPeakDetector(chromatogram, scanRange, traces, peakSelectionCriterion, peakSelectionChoice);
		}

		return scanRange;
	}

	/*
	 * Probably extract this into a separate process method.
	 */
	private IScanRange getScanRangeOptimizedByPeakDetector(IChromatogram chromatogram, IScanRange scanRange, String traces, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice) {

		List<IPeak> chromatogramPeaks = new ArrayList<>();
		/*
		 * Try to get the cached version.
		 */
		Map<String, List<IPeak>> tracesPeakMap = chromatogramPeakMap.get(chromatogram);
		if(tracesPeakMap != null) {
			chromatogramPeaks.addAll(tracesPeakMap.getOrDefault(traces, Collections.emptyList()));
		}
		/*
		 * If not cached yet, create a new copy.
		 * Process and cache chromatogram
		 */
		if(chromatogramPeaks.isEmpty()) {
			IChromatogramCSD chromatogramCopy = createChromatogramCopy(chromatogram, traces);
			if(chromatogramCopy != null) {
				trimEmptyBorders(chromatogramCopy);
				IProcessingInfo<?> processingInfo = processOptimizeChromatogram(chromatogramCopy);
				if(!processingInfo.hasErrorMessages()) {
					/*
					 * Map the peaks.
					 */
					List<IPeak> peaks = getPeaksCleaned(chromatogramCopy);
					if(!peaks.isEmpty()) {
						/*
						 * Create the trace peak map on demand.
						 */
						if(tracesPeakMap == null) {
							autoClearCache();
							tracesPeakMap = new HashMap<>();
							chromatogramPeakMap.put(chromatogram, tracesPeakMap);
						}
						tracesPeakMap.put(traces, peaks);
						chromatogramPeaks.addAll(peaks);
					}
				}
				chromatogramCopy = null;
			}
		}
		/*
		 * Collect the peaks in range.
		 * Optimize Range by using the best peak match.
		 */
		if(!chromatogramPeaks.isEmpty()) {
			List<IPeak> peaksInFocus = getPeaksInFocus(chromatogramPeaks, chromatogram, scanRange);
			if(!peaksInFocus.isEmpty()) {
				IPeak peak = getPeakByCriteria(peaksInFocus, peakSelectionCriterion, peakSelectionChoice);
				if(peak != null) {
					/*
					 * Stay in the range of the original template.
					 */
					IPeakModel peakModel = peak.getPeakModel();
					int startScan = chromatogram.getScanNumber(peakModel.getStartRetentionTime());
					startScan = startScan < scanRange.getStartScan() ? scanRange.getStartScan() : startScan;
					int stopScan = chromatogram.getScanNumber(peakModel.getStopRetentionTime());
					stopScan = stopScan > scanRange.getStopScan() ? scanRange.getStopScan() : stopScan;
					if(startScan > 0 && startScan < stopScan) {
						if(stopScan - startScan >= 2) {
							scanRange = new ScanRange(startScan, stopScan);
						}
					}
				}
			}
		}

		return scanRange;
	}

	private IPeak getPeakByCriteria(List<IPeak> peaksInFocus, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice) {

		IPeak peak = null;
		/*
		 * Sort the peak list by criterion.
		 */
		switch(peakSelectionCriterion) {
			case AREA_HIGHEST:
				Collections.sort(peaksInFocus, (p1, p2) -> Double.compare(p2.getIntegratedArea(), p1.getIntegratedArea()));
				break;
			case AREA_LOWEST:
				Collections.sort(peaksInFocus, (p1, p2) -> Double.compare(p1.getIntegratedArea(), p2.getIntegratedArea()));
				break;
			case HEIGHT_HIGHEST:
				Collections.sort(peaksInFocus, (p1, p2) -> Float.compare(p2.getPeakModel().getPeakMaximum().getTotalSignal(), p1.getPeakModel().getPeakMaximum().getTotalSignal()));
				break;
			case HEIGHT_LOWEST:
				Collections.sort(peaksInFocus, (p1, p2) -> Float.compare(p1.getPeakModel().getPeakMaximum().getTotalSignal(), p2.getPeakModel().getPeakMaximum().getTotalSignal()));
				break;
			case RETENTION_TIME_START:
				Collections.sort(peaksInFocus, (p1, p2) -> Integer.compare(p1.getPeakModel().getPeakMaximum().getRetentionTime(), p2.getPeakModel().getPeakMaximum().getRetentionTime()));
				break;
			case RETENTION_TIME_STOP:
				Collections.sort(peaksInFocus, (p1, p2) -> Integer.compare(p2.getPeakModel().getPeakMaximum().getRetentionTime(), p1.getPeakModel().getPeakMaximum().getRetentionTime()));
				break;
			default:
				break;
		}
		/*
		 * Select by choice
		 */
		int index = peakSelectionChoice.index();
		if(index >= 0 && index < peaksInFocus.size()) {
			peak = peaksInFocus.get(index);
		}

		return peak;
	}

	private List<IPeak> getPeaksCleaned(IChromatogramCSD chromatogramCopy) {

		List<IPeak> peaks = new ArrayList<>();
		if(chromatogramCopy != null) {
			for(IPeak peak : chromatogramCopy.getPeaks()) {
				if(peak instanceof IChromatogramPeak chromatogramPeak) {
					chromatogramPeak.setChromatogram(null);
				}
				peaks.add(peak);
			}
		}

		return peaks;
	}

	private List<IPeak> getPeaksInFocus(List<IPeak> chromatogramPeaks, IChromatogram chromatogram, IScanRange scanRange) {

		List<IPeak> peaksInFocus = new ArrayList<>();
		int retentionTimeStart = chromatogram.getScan(scanRange.getStartScan()).getRetentionTime();
		int retentionTimeStop = chromatogram.getScan(scanRange.getStopScan()).getRetentionTime();
		for(IPeak peak : chromatogramPeaks) {
			IPeakModel peakModel = peak.getPeakModel();
			IScan scan = peakModel.getPeakMaximum();
			int retentionTime = scan.getRetentionTime();
			if(retentionTime >= retentionTimeStart && retentionTime <= retentionTimeStop) {
				peaksInFocus.add(peak);
			}
		}

		return peaksInFocus;
	}

	private IChromatogramCSD createChromatogramCopy(IChromatogram chromatogram, String traces) {

		IChromatogramCSD chromatogramCopy = null;
		if(chromatogram instanceof IChromatogramMSD chromatogramMSD) {
			chromatogramCopy = new ChromatogramCSD();
			if(traces.isEmpty()) {
				for(IScan scan : chromatogramMSD.getScans()) {
					IScanCSD scanCopy = new ScanCSD(scan.getTotalSignal());
					scanCopy.setRetentionTime(scan.getRetentionTime());
					chromatogramCopy.addScan(scanCopy);
				}
			} else {
				DetectorType detectorType = DetectorType.MSD;
				Class<? extends ITrace> clazz = TraceFactory.getTraceType(traces, detectorType);
				if(clazz.equals(TraceHighResMSD.class)) {
					Set<TraceHighResMSD> tracesHighResMS = new HashSet<>(TraceFactory.parseTraces(traces, TraceHighResMSD.class));
					boolean enforceFullTimeRange = true;
					boolean separateTraces = false;
					List<IChromatogramMSD> chromatograms = HighResolutionSupport.extractHighResolutionData(chromatogramMSD, HeaderField.DATA_NAME, enforceFullTimeRange, tracesHighResMS, separateTraces);
					if(!chromatograms.isEmpty()) {
						IChromatogramMSD chromatogramHighResolutionMSD = chromatograms.get(0);
						for(IScan scan : chromatogramHighResolutionMSD.getScans()) {
							IScanCSD scanCopy = new ScanCSD(scan.getTotalSignal());
							scanCopy.setRetentionTime(scan.getRetentionTime());
							chromatogramCopy.addScan(scanCopy);
						}
					}
				} else if(clazz.equals(TraceTandemMSD.class)) {
					Set<TraceTandemMSD> tracesTandemMS = new HashSet<>(TraceFactory.parseTraces(traces, TraceTandemMSD.class));
					boolean enforceFullTimeRange = true;
					boolean separateTraces = false;
					List<IChromatogramMSD> chromatograms = TandemDataSupport.extractTandemData(chromatogramMSD, HeaderField.DATA_NAME, CondenseOption.STANDARD, enforceFullTimeRange, tracesTandemMS, separateTraces);
					if(!chromatograms.isEmpty()) {
						IChromatogramMSD chromatogramHighResolutionMSD = chromatograms.get(0);
						for(IScan scan : chromatogramHighResolutionMSD.getScans()) {
							IScanCSD scanCopy = new ScanCSD(scan.getTotalSignal());
							scanCopy.setRetentionTime(scan.getRetentionTime());
							chromatogramCopy.addScan(scanCopy);
						}
					}
				} else {
					Set<Integer> ions = getTraceSet(traces);
					for(IScan scan : chromatogramMSD.getScans()) {
						if(scan instanceof IScanMSD scanMSD) {
							IExtractedIonSignal extractedIonSignal = scanMSD.getExtractedIonSignal();
							float totalSignal = 0;
							for(int ion : ions) {
								totalSignal += extractedIonSignal.getAbundance(ion);
							}
							IScanCSD scanCopy = new ScanCSD(totalSignal);
							scanCopy.setRetentionTime(scan.getRetentionTime());
							chromatogramCopy.addScan(scanCopy);
						}
					}
				}
			}
		} else if(chromatogram instanceof IChromatogramCSD chromatogramCSD) {
			chromatogramCopy = new ChromatogramCSD();
			for(IScan scan : chromatogramCSD.getScans()) {
				IScanCSD scanCopy = new ScanCSD(scan.getTotalSignal());
				scanCopy.setRetentionTime(scan.getRetentionTime());
				chromatogramCopy.addScan(scanCopy);
			}
		} else if(chromatogram instanceof IChromatogramWSD chromatogramWSD) {
			chromatogramCopy = new ChromatogramCSD();
			if(traces.isEmpty()) {
				for(IScan scan : chromatogramWSD.getScans()) {
					IScanCSD scanCopy = new ScanCSD(scan.getTotalSignal());
					scanCopy.setRetentionTime(scan.getRetentionTime());
					chromatogramCopy.addScan(scanCopy);
				}
			} else {
				/*
				 * Rastered (e.g. 280) or high resolution (e.g. 280.5±1.5) wavelengths.
				 */
				Set<Integer> wavelengths = getWavelengthSet(traces);
				for(IScan scan : chromatogramWSD.getScans()) {
					if(scan instanceof IScanWSD scanWSD) {
						IExtractedWavelengthSignal extractedWavelengthSignal = scanWSD.getExtractedWavelengthSignal();
						float totalSignal = 0;
						for(int wavelength : wavelengths) {
							totalSignal += extractedWavelengthSignal.getAbundance(wavelength);
						}
						IScanCSD scanCopy = new ScanCSD(totalSignal);
						scanCopy.setRetentionTime(scan.getRetentionTime());
						chromatogramCopy.addScan(scanCopy);
					}
				}
			}
		} else if(chromatogram instanceof IChromatogramVSD) {
			/*
			 * TODO VSD
			 */
		}

		return chromatogramCopy;
	}

	/*
	 * Trace chromatograms (e.g. MS/MS MRM transitions) are often only recorded in a short
	 * time segment. As the full time range is enforced, the remaining scans are empty (0).
	 * Remove the leading and trailing empty scans, but keep a padding of empty scans.
	 * The padding (> SNIP iterations * target scan interval) ensures that the baseline,
	 * smoothing and peak detection results in the signal region are not altered.
	 * The scan density grid is aligned to absolute retention times, hence it is unchanged too.
	 */
	private void trimEmptyBorders(IChromatogramCSD chromatogramCopy) {

		List<IScan> scans = chromatogramCopy.getScans();
		int size = scans.size();
		int first = -1;
		int last = -1;
		for(int i = 0; i < size; i++) {
			if(scans.get(i).getTotalSignal() != 0) {
				if(first < 0) {
					first = i;
				}
				last = i;
			}
		}

		/*
		 * Only empty scans, keep as is and return if true.
		 */
		if(first < 0) {
			return; 
		}

		/*
		 * Nothing to trim.
		 */
		int retentionTimeStart = scans.get(first).getRetentionTime() - TRIM_PADDING_RETENTION_TIME;
		int retentionTimeStop = scans.get(last).getRetentionTime() + TRIM_PADDING_RETENTION_TIME;
		if(scans.get(0).getRetentionTime() >= retentionTimeStart && scans.get(size - 1).getRetentionTime() <= retentionTimeStop) {
			return;
		}

		List<IScan> scansTrimmed = new ArrayList<>();
		for(IScan scan : scans) {
			int retentionTime = scan.getRetentionTime();
			if(retentionTime >= retentionTimeStart && retentionTime <= retentionTimeStop) {
				scansTrimmed.add(scan);
			}
		}
		chromatogramCopy.replaceAllScans(scansTrimmed);
	}

	/*
	 * Process and cache chromatogram.
	 * Any given chromatogram ad CSD to detect peaks and find relevant ranges.
	 */
	private IProcessingInfo<?> processOptimizeChromatogram(IChromatogramCSD chromatogramCopy) {

		IProcessingInfo<?> processingInfo = new ProcessingInfo<>();
		if(chromatogramCopy == null) {
			processingInfo.addErrorMessage("Chromatogram Copy", "The copy is null, hence I can't process it.");
		} else {
			/*
			 * Settings
			 */
			ChromatogramSupport.calculateScanIntervalAndDelay(chromatogramCopy);
			IChromatogramSelectionCSD chromatogramSelectionCSD = new ChromatogramSelectionCSD(chromatogramCopy);
			/*
			 * Zero Set
			 */
			org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.zeroset.core.ChromatogramFilterCSD zeroSetFilter = new org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.zeroset.core.ChromatogramFilterCSD();
			org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.zeroset.core.settings.FilterSettingsCSD filterSettings = new org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.zeroset.core.settings.FilterSettingsCSD();
			zeroSetFilter.applyFilter(chromatogramSelectionCSD, filterSettings, new NullProgressMonitor());
			/*
			 * Scan Density
			 */
			FilterScanDensity filterScanDensity = new FilterScanDensity();
			FilterSettingsScanDensity filterSettingsScanDensity = new FilterSettingsScanDensity();
			filterSettingsScanDensity.setScansPerSecond(5);
			filterSettingsScanDensity.setProcessReferencedChromatograms(false);
			filterSettingsScanDensity.setMergeScans(false);
			filterScanDensity.applyFilter(chromatogramSelectionCSD, filterSettingsScanDensity, new NullProgressMonitor());
			/*
			 * Savitzgy-Golay
			 */
			ChromatogramFilterCSD savitzgyGolayFilter = new ChromatogramFilterCSD();
			ChromatogramFilterSettings savitzgyGolaySettings = new ChromatogramFilterSettings();
			for(int i = 0; i <= 4; i++) {
				savitzgyGolaySettings.setOrder(2);
				savitzgyGolaySettings.setWidth(5 + (i * 2));
				savitzgyGolayFilter.applyFilter(chromatogramSelectionCSD, savitzgyGolaySettings, new NullProgressMonitor());
			}
			/*
			 * Baseline (SNIP)
			 */
			BaselineDetector baselineDetector = new BaselineDetector();
			BaselineDetectorSettings baselineDetectorSettings = new BaselineDetectorSettings();
			baselineDetectorSettings.setIterations(175);
			baselineDetectorSettings.setWindowSize(25);
			baselineDetectorSettings.setSpecificTraces("");
			baselineDetector.setBaseline(chromatogramSelectionCSD, baselineDetectorSettings, new NullProgressMonitor());
			/*
			 * Baseline Subtract
			 */
			org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.baselinesubtract.core.ChromatogramFilter baselineSubtractFilter = new org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.baselinesubtract.core.ChromatogramFilter();
			org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.baselinesubtract.settings.ChromatogramFilterSettings baselineSubtractSettings = new org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.baselinesubtract.settings.ChromatogramFilterSettings();
			baselineSubtractFilter.applyFilter(chromatogramSelectionCSD, baselineSubtractSettings, new NullProgressMonitor());
			/*
			 * Remove Negative/Empty Scans
			 */
			List<IScan> scansValid = new ArrayList<>();
			for(IScan scan : chromatogramCopy.getScans()) {
				if(scan.getTotalSignal() > 0) {
					scansValid.add(scan);
				}
			}
			chromatogramCopy.replaceAllScans(scansValid);
			chromatogramSelectionCSD.reset();
			/*
			 * Peak Detector First Derivative
			 */
			PeakDetectorCSD peakDetectorCSD = new PeakDetectorCSD();
			PeakDetectorSettingsCSD peakDetectorSettingsCSD = new PeakDetectorSettingsCSD();
			peakDetectorSettingsCSD.setDetectorType(org.eclipse.chemclipse.chromatogram.xxd.peak.detector.supplier.firstderivative.model.DetectorType.CB);
			peakDetectorSettingsCSD.setMinimumSignalToNoiseRatio(0);
			peakDetectorSettingsCSD.setMovingAverageWindowSize(3);
			peakDetectorSettingsCSD.setOptimizeBaseline(false);
			peakDetectorSettingsCSD.setThreshold(Threshold.OFF);
			peakDetectorSettingsCSD.setUseNoiseSegments(true);
			processingInfo.addMessages(peakDetectorCSD.detect(chromatogramSelectionCSD, peakDetectorSettingsCSD, new NullProgressMonitor()));
			/*
			 * Peak Integration
			 */
			PeakIntegrator peakIntegrator = new PeakIntegrator();
			PeakIntegrationSettings peakIntegrationSettings = new PeakIntegrationSettings();
			peakIntegrationSettings.setIncludeBackground(false);
			peakIntegrationSettings.setUseAreaConstraint(true);
			peakIntegrator.integrate(chromatogramCopy.getPeaks(), peakIntegrationSettings, new NullProgressMonitor());
		}

		return processingInfo;
	}

	private IChromatogramPeak extractChromatogramPeakCSD(IChromatogramCSD chromatogram, IScanRange scanRange, IntensityRange intensityRange, boolean includeBackground, boolean autoAdjustScanRange, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice) {

		IChromatogramPeak peak = null;

		scanRange = getScanRangeOptimizedByPeakDetector(chromatogram, scanRange, peakSelectionCriterion, peakSelectionChoice, "", autoAdjustScanRange);
		if(intensityRange != null) {
			peak = PeakBuilderCSD.createPeak(chromatogram, scanRange, intensityRange.getStartIntensity(), intensityRange.getStopIntensity());
		} else {
			peak = PeakBuilderCSD.createPeak(chromatogram, scanRange, includeBackground);
		}

		return peak;
	}

	private IChromatogramPeak extractChromatogramPeakMSD(IChromatogramMSD chromatogram, IScanRange scanRange, String traces, IntensityRange intensityRange, boolean includeBackground, boolean autoAdjustScanRange, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice) {

		IChromatogramPeak peak = null;
		if(!traces.isEmpty()) {
			DetectorType detectorType = DetectorType.MSD;
			Class<? extends ITrace> clazz = TraceFactory.getTraceType(traces, detectorType);
			if(clazz.equals(TraceHighResMSD.class)) {
				/*
				 * HighResMS
				 */
				peak = extractPeakByScanRangeHighResolutionMS(chromatogram, scanRange, peakSelectionCriterion, peakSelectionChoice, traces, intensityRange, includeBackground, autoAdjustScanRange);
			} else if(clazz.equals(TraceTandemMSD.class)) {
				/*
				 * TandemMS
				 */
				peak = extractPeakByScanRangeTandemMS(chromatogram, scanRange, peakSelectionCriterion, peakSelectionChoice, traces, intensityRange, includeBackground, autoAdjustScanRange);
			} else {
				/*
				 * NominalMS
				 * Must be called with 'exclude' mode, so given ions will be 'excluded' from AbstractScan#removeIons.
				 */
				scanRange = getScanRangeOptimizedByPeakDetector(chromatogram, scanRange, peakSelectionCriterion, peakSelectionChoice, traces, autoAdjustScanRange);
				if(intensityRange != null) {
					peak = PeakBuilderMSD.createPeak(chromatogram, scanRange, intensityRange.getStartIntensity(), intensityRange.getStopIntensity(), getTraceSet(traces), MarkedTraceModus.EXCLUDE);
				} else {
					peak = PeakBuilderMSD.createPeak(chromatogram, scanRange, includeBackground, getTraceSet(traces), MarkedTraceModus.EXCLUDE);
				}
			}
		} else {
			scanRange = getScanRangeOptimizedByPeakDetector(chromatogram, scanRange, peakSelectionCriterion, peakSelectionChoice, traces, autoAdjustScanRange);
			if(intensityRange != null) {
				peak = PeakBuilderMSD.createPeak(chromatogram, scanRange, intensityRange.getStartIntensity(), intensityRange.getStopIntensity());
			} else {
				peak = PeakBuilderMSD.createPeak(chromatogram, scanRange, includeBackground);
			}
		}

		return peak;
	}

	private IChromatogramPeak extractChromatogramPeakWSD(IChromatogramWSD chromatogram, IScanRange scanRange, String traces, IntensityRange intensityRange, boolean includeBackground, boolean autoAdjustScanRange, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice) {

		IChromatogramPeak peak = null;
		if(!traces.isEmpty()) {
			/*
			 * Optimize the scan range on the extracted wavelength chromatogram,
			 * the same as it is done for MSD (TraceNominalMSD / TraceHighResMSD).
			 * The TIC range is not optimized on purpose to keep the established results.
			 */
			scanRange = getScanRangeOptimizedByPeakDetector(chromatogram, scanRange, peakSelectionCriterion, peakSelectionChoice, traces, autoAdjustScanRange);
			/*
			 * Rastered (e.g. 280) or high resolution (e.g. 280.5±1.5) wavelengths.
			 */
			Set<Integer> wavelengths = getWavelengthSet(traces);
			if(intensityRange != null) {
				peak = PeakBuilderWSD.createPeak(chromatogram, scanRange, intensityRange.getStartIntensity(), intensityRange.getStopIntensity(), wavelengths);
			} else {
				/*
				 * Must be called with 'exclude' mode, so given wavelengths will be 'excluded' from
				 * AbstractScanWSD#getTotalSignal(IMarkedTraces) removal, the same as for MSD.
				 * 'include' would sum up all wavelengths except the given traces.
				 */
				peak = PeakBuilderWSD.createPeak(chromatogram, scanRange, includeBackground, wavelengths, MarkedTraceModus.EXCLUDE);
				reducePeakScanToWavelengths(chromatogram, peak, wavelengths);
			}
		} else {
			if(intensityRange != null) {
				peak = PeakBuilderWSD.createPeak(chromatogram, scanRange, intensityRange.getStartIntensity(), intensityRange.getStopIntensity());
			} else {
				peak = PeakBuilderWSD.createPeak(chromatogram, scanRange, includeBackground);
			}
		}

		return peak;
	}

	/**
	 * The peak builder copies the complete spectrum at the peak maximum.
	 * Reduce it to the given wavelengths and remove the background, so that
	 * the peak spectrum matches the integrated trace area. This is equivalent
	 * to the MSD peak mass spectrum that contains the selected ions only.
	 *
	 * @param chromatogram
	 * @param peak
	 * @param wavelengths
	 */
	private void reducePeakScanToWavelengths(IChromatogramWSD chromatogram, IChromatogramPeak peak, Set<Integer> wavelengths) {

		if(peak != null && peak.getPeakModel().getPeakMaximum() instanceof IScanWSD peakScan) {
			IPeakModel peakModel = peak.getPeakModel();
			int retentionTime = peakModel.getRetentionTimeAtPeakMaximum();
			/*
			 * Raw signals of the available wavelengths.
			 */
			IScan scan = chromatogram.getScan(chromatogram.getScanNumber(retentionTime));
			Map<Integer, Float> signals = new TreeMap<>();
			if(scan instanceof IScanWSD scanWSD) {
				IExtractedWavelengthSignal extractedWavelengthSignal = scanWSD.getExtractedWavelengthSignal();
				for(int wavelength : wavelengths) {
					if(scanWSD.getScanSignal((float)wavelength).isPresent()) {
						signals.put(wavelength, extractedWavelengthSignal.getAbundance(wavelength));
					}
				}
			}
			/*
			 * Distribute the background corrected signal on the traces.
			 */
			if(!signals.isEmpty()) {
				boolean positive = signals.values().stream().allMatch(s -> s > 0);
				double sum = signals.values().stream().mapToDouble(Float::doubleValue).sum();
				/*
				 * The background is calculated on the traces, hence it can be subtracted directly.
				 * Don't use peakModel.getPeakAbundance(), as it returns the total signal of the
				 * (not yet reduced) complete spectrum.
				 */
				float peakAbundance = Math.max(0.0f, (float)(sum - peakModel.getBackgroundAbundance(retentionTime)));
				peakScan.deleteScanSignals();
				for(Map.Entry<Integer, Float> entry : signals.entrySet()) {
					double share = (positive && sum > 0) ? entry.getValue() / sum : 1.0d / signals.size();
					peakScan.addScanSignal(new ScanSignalWSD(entry.getKey(), (float)(peakAbundance * share)));
				}
			}
		}
	}

	private IChromatogramPeak extractPeakByScanRangeHighResolutionMS(IChromatogramMSD chromatogram, IScanRange scanRange, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice, String traces, IntensityRange intensityRange, boolean includeBackground, boolean autoAdjustScanRange) {

		IChromatogramPeak peak = null;
		int retentionTimeStart = chromatogram.getScan(scanRange.getStartScan()).getRetentionTime();
		int retentionTimeStop = chromatogram.getScan(scanRange.getStopScan()).getRetentionTime();
		Set<TraceHighResMSD> tracesHighResolution = new HashSet<>(TraceFactory.parseTraces(traces, TraceHighResMSD.class));
		boolean enforceFullTimeRange = true;
		boolean separateTraces = false;
		List<IChromatogramMSD> chromatograms = HighResolutionSupport.extractHighResolutionData(chromatogram, HeaderField.DATA_NAME, enforceFullTimeRange, tracesHighResolution, separateTraces);
		if(!chromatograms.isEmpty()) {
			/*
			 * Scan Range
			 * Recalculate as the number of scans may have been altered.
			 */
			IChromatogramMSD chromatogramMSD = chromatograms.get(0);
			int startScan = chromatogramMSD.getScanNumber(retentionTimeStart);
			int stopScan = chromatogramMSD.getScanNumber(retentionTimeStop);
			IScanRange scanRangeHighRes = new ScanRange(startScan, stopScan);
			/*
			 * Must be called with 'exclude' mode, so given ions will be 'excluded' from AbstractScan#removeIons.
			 * Empty traces "" is important as the chromatogram has been extracted already.
			 */
			scanRange = getScanRangeOptimizedByPeakDetector(chromatogramMSD, scanRangeHighRes, peakSelectionCriterion, peakSelectionChoice, "", autoAdjustScanRange);
			if(intensityRange != null) {
				peak = PeakBuilderMSD.createPeak(chromatogramMSD, scanRange, intensityRange.getStartIntensity(), intensityRange.getStopIntensity());
			} else {
				peak = PeakBuilderMSD.createPeak(chromatogramMSD, scanRange, includeBackground);
			}
			/*
			 * Remove the reference chromatogram / free memory
			 */
			if(peak != null) {
				if(peak instanceof ChromatogramPeakMSD peakMSD) {
					peakMSD.setChromatogram(chromatogram);
				}
			}
			chromatogram.getReferencedChromatograms().remove(chromatogramMSD);
			chromatogramMSD = null;
		}

		return peak;
	}

	private IChromatogramPeak extractPeakByScanRangeTandemMS(IChromatogramMSD chromatogram, IScanRange scanRange, PeakSelectionCriterion peakSelectionCriterion, PeakSelectionChoice peakSelectionChoice, String traces, IntensityRange intensityRange, boolean includeBackground, boolean autoAdjustScanRange) {

		IChromatogramPeak peak = null;
		/*
		 * Map the existing chromatogram references by traces.
		 */
		int retentionTimeStart = chromatogram.getScan(scanRange.getStartScan()).getRetentionTime();
		int retentionTimeStop = chromatogram.getScan(scanRange.getStopScan()).getRetentionTime();
		Set<TraceTandemMSD> tracesTandem = new HashSet<>(TraceFactory.parseTraces(traces, TraceTandemMSD.class));
		boolean enforceFullTimeRange = true;
		boolean separateTraces = false;
		List<IChromatogramMSD> chromatograms = getChromatogramsTandemMS(chromatogram, tracesTandem);
		if(chromatograms.isEmpty()) {
			chromatograms = TandemDataSupport.extractTandemData(chromatogram, HeaderField.DATA_NAME, CondenseOption.STANDARD, enforceFullTimeRange, tracesTandem, separateTraces);
		}

		if(!chromatograms.isEmpty()) {
			/*
			 * Scan Range
			 * Recalculate as the number of scans may have been altered.
			 */
			IChromatogramMSD chromatogramMSD = chromatograms.get(0);
			int startScan = chromatogramMSD.getScanNumber(retentionTimeStart);
			int stopScan = chromatogramMSD.getScanNumber(retentionTimeStop);
			IScanRange scanRangeTandem = new ScanRange(startScan, stopScan);
			/*
			 * Must be called with 'exclude' mode, so given ions will be 'excluded' from AbstractScan#removeIons.
			 * Empty traces "" is important as the chromatogram has been extracted already.
			 */
			scanRange = getScanRangeOptimizedByPeakDetector(chromatogramMSD, scanRangeTandem, peakSelectionCriterion, peakSelectionChoice, "", autoAdjustScanRange);
			/*
			 * The reference chromatogram contains IIonMSn ions, hence the
			 * peak mass spectrum keeps the ion transitions, e.g. 107 > 91.0 @20.
			 */
			if(intensityRange != null) {
				peak = PeakBuilderMSD.createPeak(chromatogramMSD, scanRange, intensityRange.getStartIntensity(), intensityRange.getStopIntensity());
			} else {
				peak = PeakBuilderMSD.createPeak(chromatogramMSD, scanRange, includeBackground);
			}
			/*
			 * The peak belongs to the main chromatogram.
			 * The trace reference chromatograms are kept as they are reused
			 * by the following detector settings. The extracted chromatogram
			 * (fallback) is not added as reference, hence it is freed anyhow.
			 */
			if(peak != null) {
				if(peak instanceof ChromatogramPeakMSD peakMSD) {
					peakMSD.setChromatogram(chromatogram);
				}
			}
		}

		return peak;
	}

	/**
	 * Returns the trace reference chromatogram, e.g. created via:
	 * TandemDataSupport.extractTandemData(..., separateTraces = true)
	 * The reference chromatograms are named by their trace, e.g. "107 > 91.0 @20".
	 * If several traces are requested (combined), the trace reference chromatograms
	 * are merged. If not all traces are available, an empty list is returned.
	 */
	private List<IChromatogramMSD> getChromatogramsTandemMS(IChromatogramMSD chromatogram, Set<TraceTandemMSD> tracesTandem) {

		Map<String, IChromatogramMSD> chromatogramMap = new HashMap<>();
		for(IChromatogram chromatogramReference : chromatogram.getReferencedChromatograms()) {
			if(chromatogramReference instanceof IChromatogramMSD chromatogramMSD) {
				chromatogramMap.putIfAbsent(chromatogramMSD.getDataName(), chromatogramMSD);
			}
		}

		List<IChromatogramMSD> chromatogramsTrace = new ArrayList<>();
		for(TraceTandemMSD traceTandem : tracesTandem) {
			IChromatogramMSD chromatogramMSD = chromatogramMap.get(traceTandem.toString());
			if(chromatogramMSD == null) {
				return new ArrayList<>();
			}
			chromatogramsTrace.add(chromatogramMSD);
		}

		List<IChromatogramMSD> chromatograms = new ArrayList<>();
		if(chromatogramsTrace.size() == 1) {
			chromatograms.add(chromatogramsTrace.get(0));
		} else if(chromatogramsTrace.size() > 1) {
			chromatograms.add(mergeChromatogramsTandemMS(chromatogram, chromatogramsTrace));
		}

		return chromatograms;
	}

	/*
	 * The peak mass spectrum shall contain all requested ion transitions.
	 */
	private IChromatogramMSD mergeChromatogramsTandemMS(IChromatogramMSD chromatogram, List<IChromatogramMSD> chromatogramsTrace) {

		Map<Integer, List<IIon>> scanIonsMap = new TreeMap<>();
		for(IChromatogramMSD chromatogramTrace : chromatogramsTrace) {
			for(IScan scan : chromatogramTrace.getScans()) {
				if(scan instanceof IScanMSD scanMSD) {
					scanIonsMap.computeIfAbsent(scan.getRetentionTime(), _ -> new ArrayList<>()).addAll(scanMSD.getIons());
				}
			}
		}

		IChromatogramMSD chromatogramMerged = new ChromatogramMSD();
		chromatogramMerged.setConverterId(chromatogram.getConverterId());
		for(Map.Entry<Integer, List<IIon>> entry : scanIonsMap.entrySet()) {
			RegularMassSpectrum scanMSD = new RegularMassSpectrum();
			scanMSD.setRetentionTime(entry.getKey());
			scanMSD.addIons(entry.getValue(), false);
			chromatogramMerged.addScan(scanMSD);
		}
		ChromatogramSupport.calculateScanIntervalAndDelay(chromatogramMerged);

		return chromatogramMerged;
	}

	private boolean isTandemMS(String traces) {

		if(traces != null && !traces.isEmpty()) {
			return TraceTandemMSD.class.equals(TraceFactory.getTraceType(traces, DetectorType.MSD));
		}

		return false;
	}

	private IScanRange optimizeRange(IChromatogram chromatogram, int startScan, int stopScan, String traces) {

		int scanWidth = stopScan - startScan + 1;
		int partLength = scanWidth / 4;
		/*
		 * Assume max value in ~ in the middle.
		 */
		float maxSignalCenter = Float.MIN_VALUE;
		int centerScan = startScan;
		for(int i = startScan + partLength; i <= stopScan - partLength; i++) {
			float signal = getScanSignal(chromatogram, i, traces);
			if(signal > maxSignalCenter) {
				maxSignalCenter = signal;
				centerScan = i;
			}
		}
		/*
		 * Left border optimization
		 */
		float minSignalLeft = Float.MAX_VALUE;
		int startScanOptimized = startScan;
		for(int i = startScan; i < centerScan; i++) {
			float signal = getScanSignal(chromatogram, i, traces);
			if(signal < minSignalLeft) {
				minSignalLeft = signal;
				startScanOptimized = i;
			}
		}
		/*
		 * Right border optimization
		 */
		float minSignalRight = Float.MAX_VALUE;
		int stopScanOptimized = stopScan;
		for(int i = stopScan; i > centerScan; i--) {
			float signal = getScanSignal(chromatogram, i, traces);
			if(signal < minSignalRight) {
				minSignalRight = signal;
				stopScanOptimized = i;
			}
		}

		return new ScanRange(startScanOptimized, stopScanOptimized);
	}

	private float getScanSignal(IChromatogram chromatogram, int scanNumber, String traces) {

		float scanSignal = 0.0f;
		IScan scan = chromatogram.getScan(scanNumber);
		if(scan instanceof IScanMSD scanMSD) {
			IExtractedIonSignal extractedIonSignal = scanMSD.getExtractedIonSignal();
			Set<Integer> traceSet = getTraceSet(traces);
			for(int trace : traceSet) {
				scanSignal += extractedIonSignal.getAbundance(trace);
			}
		} else {
			scanSignal = scan.getTotalSignal();
		}

		return scanSignal;
	}

	private IPeak getReferencePeak(List<? extends IPeak> peaks, String name) {

		for(IPeak peak : peaks) {
			ILibraryInformation libraryInformation = IIdentificationTarget.getLibraryInformation(peak);
			if(libraryInformation != null) {
				if(name.equals(libraryInformation.getName())) {
					return peak;
				}
			}
		}
		return null;
	}

	private boolean isUseRetentionIndex(AbstractSetting setting) {

		return PositionDirective.RETENTION_INDEX.equals(setting.getPositionDirective());
	}

	private void autoClearCache() {

		/*
		 * Cache at a maximum 10 chromatogram
		 * peak lists to enable a balance of
		 * performance improvements and saving
		 * memory.
		 */
		if(chromatogramPeakMap.size() > 10) {
			clearCache();
		}
	}

	private Set<Integer> getTraceSet(String content) {

		Set<Integer> traces = new HashSet<>();
		for(ITrace trace : TraceFactory.parseTraces(content, TraceGeneric.class)) {
			traces.add((int)Math.round(trace.getValue()));
		}

		return traces;
	}

	/**
	 * Returns all wavelengths (nm) of the given WSD traces.
	 *
	 * @param content
	 * @return {@link Set}
	 */
	private Set<Integer> getWavelengthSet(String content) {

		Set<Integer> wavelengths = new HashSet<>();
		for(Set<Integer> wavelengthGroup : getWavelengthGroups(content)) {
			wavelengths.addAll(wavelengthGroup);
		}

		return wavelengths;
	}

	/**
	 * Returns the wavelengths (nm) of each WSD trace, e.g.:
	 * 280 (TraceRasteredWSD) -> [280]
	 * 280.5±1.5 (TraceHighResWSD) -> [279, 280, 281, 282]
	 *
	 * @param content
	 * @return {@link List}
	 */
	private List<Set<Integer>> getWavelengthGroups(String content) {

		List<Set<Integer>> wavelengthGroups = new ArrayList<>();
		Class<? extends ITrace> clazz = TraceFactory.getTraceType(content, DetectorType.WSD);
		if(clazz.equals(TraceHighResWSD.class)) {
			for(TraceHighResWSD trace : TraceFactory.parseTraces(content, TraceHighResWSD.class)) {
				Set<Integer> wavelengths = new HashSet<>();
				int start = (int)Math.ceil(trace.getStartWavelength());
				int stop = (int)Math.floor(trace.getStopWavelength());
				for(int wavelength = start; wavelength <= stop; wavelength++) {
					if(wavelength > 0) {
						wavelengths.add(wavelength);
					}
				}
				/*
				 * The range might not contain a full nanometer, e.g. 280.3±0.1
				 */
				if(wavelengths.isEmpty()) {
					wavelengths.add((int)Math.round(trace.getWavelength()));
				}
				wavelengthGroups.add(wavelengths);
			}
		} else {
			for(ITrace trace : TraceFactory.parseTraces(content, TraceGeneric.class)) {
				Set<Integer> wavelengths = new HashSet<>();
				wavelengths.add((int)Math.round(trace.getValue()));
				wavelengthGroups.add(wavelengths);
			}
		}

		return wavelengthGroups;
	}
}