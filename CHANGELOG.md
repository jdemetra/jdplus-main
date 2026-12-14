# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project adheres
to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Fixed

- ![OTHER] Fix "missing" day when loading v2 workspace with time span "to" or "between" [#1142](https://github.com/jdemetra/jd3-main/issues/1142)

## [3.10.0] - 2026-12-04

### Added

- ![IO] Migrate SDMX plugin to main [#1079](https://github.com/jdemetra/jd3-main/issues/1079)
- ![UI] Add search bar for output items selection [#1097](https://github.com/jdemetra/jd3-main/issues/1097)
- ![UI] Add Quick Search for SDMX sources [#1116](https://github.com/jdemetra/jd3-main/issues/1116)
- ![UI] Add Quick Search for open windows [#1118](https://github.com/jdemetra/jd3-main/issues/1118)
- ![UI] Add Quick Search for data sources [#1119](https://github.com/jdemetra/jd3-main/issues/1119)
- ![UI] Add Quick Search for workspace items [#1122](https://github.com/jdemetra/jd3-main/issues/1122)
- ![UI] Add Search Everywhere dialog [#1120](https://github.com/jdemetra/jd3-main/issues/1120)
- ![UI] Add rename window when copying spec to workspace [#1095](https://github.com/jdemetra/jdplus-main/issues/1095)
- ![UI] Add selection mode in calendar-like grid for outliers to delete multiple outliers.

### Changed

- ![UI] Added buttons to apply or discard changes in specification editors and dialogs, exit button discards changes [#1084](https://github.com/jdemetra/jdplus-main/issues/1084)

### Fixed

- ![OTHER] jwsacruncher launcher fails when its path contains blank characters [#1075](https://github.com/jdemetra/jd3-main/issues/1075)
- ![OTHER] Generate output in the csv matrix for statistical tests [#1077](https://github.com/jdemetra/jd3-main/issues/1077)
- ![IO] Fix XML entity size limits [#1085](https://github.com/jdemetra/jd3-main/issues/1085)
- ![UI] Fix logo in shortcuts [#261](https://github.com/jdemetra/jdplus-main/issues/261)
- ![UI] Fixed cell height for new items in variables editor to display user-defined variables properly [#1084](https://github.com/jdemetra/jdplus-main/issues/1084)
- ![UI][IO] Fixed switching the reference specification from a TramoSeats specification to X13 or vice versa by applying it to the estimation specification. Refreshing the model ignores the initial result specification in that case. [#843](https://github.com/jdemetra/jdplus-main/issues/843)
- ![UI] Serious spelling mistake: Ouput instead of Output [#1089](https://github.com/jdemetra/jd3-main/issues/1089)

## [3.9.0] - 2026-09-14

### Added

- ![UI] Add display of ts metadata in Properties panel when an SaItem is selected in a multi-document.
- ![UI]![IO] Add configurator for editing an SaItems's metadata. Interface for adding metadata keys to the configurator's autocomplete feature.

### Fixed

- ![STAT] Fix NPE for final filters [#1029](https://github.com/jdemetra/jdplus-main/issues/1029)
- ![STAT] Fix QS test instead of Friedman test in some cases [#1058](https://github.com/jdemetra/jdplus-main/issues/1058)
- ![OTHER] Fix reload of old workspaces (without frequency) [#1039](https://github.com/jdemetra/jd3-main/issues/1039)

## [3.8.0] - 2026-07-02

### Added

- ![STAT] ![UI] Add cross-validation algorithm for seasonal filter selection in the X-11 algorithm, including updates to core routines and the user interface
- ![STAT] ![UI] Add frequency in SA specifications
- ![STAT] Add preliminary tests for the presence of trading days effects in Tramo-Seats and X13
- ![OTHER] Add JDemetra+ to the EU Open Source Solutions Catalogue [#912](https://github.com/jdemetra/jd3-main/issues/912)
- ![STAT] ![UI] Add copy spec to workspace, export spec to file and import spec from file for SA-Items in multi-docs. [#776](https://github.com/jdemetra/jdplus-main/issues/776)
- ![STAT] ![UI] Add automatic display of additional workspace parameters like filename in Properties panel.

### Changed

- ![IO] Improve I/O of CSV files [#163](https://github.com/jdemetra/jd3-main/issues/163)

### Fixed

- ![UI] Fix Specification view when switching between SaItems with different frequencies [#938](https://github.com/jdemetra/jdplus-main/pull/938)
- ![UI] Fix JGrid blank color name on FlatLaf [#840](https://github.com/jdemetra/jdplus-main/issues/840)
- ![UI] Fix JGrid focus [#617](https://github.com/jdemetra/jdplus-main/issues/617)
- ![UI] Fix config import in ProvidersTopComponent [#963](https://github.com/jdemetra/jd3-main/issues/963)
- ![IO] Fix parsing of legacy TS meta [#989](https://github.com/jdemetra/jd3-main/issues/989)
- ![OTHER] Fix missing ARM-based packages in releases [#958](https://github.com/jdemetra/jd3-main/issues/958)
- ![OTHER] Fix warnings when running CLI with Java25+ [#1002](https://github.com/jdemetra/jd3-main/issues/1002)
- ![STAT] Fix no bias correction in log-additive X11 decomposition

## [3.7.1] - 2026-03-06

### Fixed

- ![OTHER] Fix Maven phase in build-and-test workflow

## [3.7.0] - 2026-03-06

### Added

- ![IO] Add arrays output in the cruncher [#874](https://github.com/jdemetra/jdplus-main/issues/874)
- ![UI] Add logging of the automatic model identification (TRAMO-SEATS, X13)
- ![OTHER] Add option to retrieve desktop application version in headless environment [#556](https://github.com/jdemetra/jdplus-main/issues/556)
- ![OTHER] Add basic Maven archetype module [#916](https://github.com/jdemetra/jdplus-main/issues/916)

### Changed

- ![UI] Desktop package cleanup [#911](https://github.com/jdemetra/jdplus-main/issues/911)
- ![IO] Improve data collector to include any multiple of ChronoUnit [#825](https://github.com/jdemetra/jdplus-main/issues/825)
- ![IO] Fix missing results in the SA multi-processing matrix view
- ![STAT] Change seasonality tests for SA series (use of the differencing order of the regarima model when it is available to avoid misleading results)
- ![STAT] Improve the implementation of the augmented Kalman filter
- ![OTHER] Migrate to Java 21 [#160](https://github.com/jdemetra/jdplus-main/issues/160)

### Fixed

- ![UI] Fix split-into-yearly-components on daily data [#839](https://github.com/jdemetra/jdplus-main/pull/839)
- ![UI] Fix slow charts when displaying lots of observations [#844](https://github.com/jdemetra/jdplus-main/issues/844)
- ![UI] Fix DateSelectorUI showing "from"/"to" default values without setting them [#856](https://github.com/jdemetra/jdplus-main/issues/856)
- ![STAT] Fix errors in the dynamics of some state space forms (seasonal component, composite models, ARMA models (second form))

## [3.6.0] - 2025-11-20

### Added

- ![STAT] Add support of compact notation in ISO 8601 time interval [#159](https://github.com/jdemetra/jdplus-main/issues/159)
- ![OTHER] Add Windows aarch_64 to standalone binaries [#659](https://github.com/jdemetra/jdplus-main/issues/659)

### Changed

- ![STAT] Change the definition of the deterministic component in the preadjustment phase (exclude trend constant as in version 2)  [#756](https://github.com/jdemetra/jdplus-main/issues/756)
- ![STAT] Fail the modeling of a series with negative values if a log-transformation is specified in the parameters (X13, Tramo-Seats) [#894](https://github.com/jdemetra/jdplus-main/issues/894)
- ![UI] Unify period display in GUI [#489](https://github.com/jdemetra/jdplus-main/issues/489)
- ![UI] Improve workspace feedback [#661](https://github.com/jdemetra/jdplus-main/issues/661), [#802](https://github.com/jdemetra/jdplus-main/issues/802), [#420](https://github.com/jdemetra/jdplus-main/issues/420)
- ![UI] Update reset zoom menu item text to improve clarity [#601](https://github.com/jdemetra/jdplus-main/issues/601)

### Fixed

- ![STAT] Fix a bug in trend constant variable [#756](https://github.com/jdemetra/jdplus-main/issues/756)
- ![UI] Add project version to cachedir path [#555](https://github.com/jdemetra/jdplus-main/issues/555)
- ![UI] Fix IllegalStateException in JTsVariableList [#711](https://github.com/jdemetra/jdplus-main/issues/711)
- ![UI] Fix scrolling for long list of pre-specified outliers [#667](https://github.com/jdemetra/jdplus-main/issues/667)
- ![UI] Fix SaItem duplication in SaBatchUI [#761](https://github.com/jdemetra/jdplus-main/issues/761) and [#689](https://github.com/jdemetra/jdplus-main/issues/689)
- ![UI] Fix InvalidPathException when displaying exceptions [#806](https://github.com/jdemetra/jdplus-main/issues/806)
- ![UI] Fix select all menu item behavior [#607](https://github.com/jdemetra/jdplus-main/issues/607)
- ![UI] Fix missing metadata in details view and properties in SaBatchUI

## [3.5.1] - 2025-06-12

### Added

- ![IO] Add missing items in the dictionaries (partim) [#570](https://github.com/jdemetra/jdplus-main/issues/570)
- ![UI] Add handling of priorities in multi-processing [#611](https://github.com/jdemetra/jdplus-main/issues/611)

### Changed

- ![OTHER] Migrate OSSRH to Central Portal [#641](https://github.com/jdemetra/jdplus-main/issues/641)
- ![OTHER] Migrate protobuf-maven-plugin from org.xolstice.maven.plugins to io.github.ascopes [#658](https://github.com/jdemetra/jdplus-main/issues/658)

### Fixed

- ![UI] Fix missing handling of workspace events (save/saveas) [#602](https://github.com/jdemetra/jdplus-main/issues/602)
- ![UI] Fix flaky clipboard on Windows [#632](https://github.com/jdemetra/jdplus-main/issues/632)
- ![UI] Fix removal of single dates from calendars [#624](https://github.com/jdemetra/jdplus-main/issues/624)
- ![UI] Fix handling of SA specifications [#639](https://github.com/jdemetra/jdplus-main/issues/639)

## [3.5.0] - 2025-04-09

### Added

- ![IO] Add missing items in the dictionaries (partim) [#564](https://github.com/jdemetra/jdplus-main/issues/564)
- ![IO] Add (partial) reset of SA-Processing [#572](https://github.com/jdemetra/jdplus-main/issues/572)

### Changed

- ![UI] Change "error" message for large differences between sa and raw annual totals to "severe" [#567](https://github.com/jdemetra/jdplus-main/issues/567)
- ![UI] Display more series in the details of the pre-processing panel (REGARIMA models) [#561](https://github.com/jdemetra/jdplus-main/issues/561)
- ![OTHER] Upgrade to last protobuf libraries

### Fixed

- ![STAT] Correct the handling of short series in X11
- ![STAT] Correct the handling of backcasting in X11
- ![STAT] Correct the detection of outliers with pre-specified seasonal outliers [#561](https://github.com/jdemetra/jdplus-main/issues/561)
- ![UI] Correct the revision analysis panel for short series
- ![UI] Fix missing split into yearly components feature [#550](https://github.com/jdemetra/jdplus-main/issues/550)
- ![UI] Remove DEBUG option in contextual menu [#535](https://github.com/jdemetra/jdplus-main/issues/535)
- ![UI] Fix startup crash on Java 21 [#551](https://github.com/jdemetra/jdplus-main/issues/551)
- ![UI] Fix incompatibility with plug-ins of Incubator
- ![UI] Fix a bug in the restore of specifications in multi-saprocessing [#565](https://github.com/jdemetra/jdplus-main/issues/565)

## [3.4.0] - 2025-02-13

### Added

- ![IO] Add option to CsvMatrixOutput to output the full column names instead of always outputting shortened ones [#394](https://github.com/jdemetra/jdplus-main/issues/394)

### Changed

- Modernize use of NIO API
- ![UI] Display automatically the selection box of specifications in a multi-processing window when some series are added while the default specification is not defined.

### Fixed

- ![STAT] Correct the refreshing of models with Julian Easter [#465](https://github.com/jdemetra/jdplus-main/issues/465)
- ![STAT] Correct a bug in the estimation of an ARIMA model using multiple starting points (X13 only, under very specific conditions)
- ![STAT] Add a missing revision policy in the cruncher [#495](https://github.com/jdemetra/jdplus-main/issues/495)
- ![IO] Use the same name for "SAProcessing" in java and R
- ![IO] Add missing information in the exports of the residuals of REGARIMA models
- ![UI] Correct the "Check Last" user interface [#511](https://github.com/jdemetra/jdplus-main/issues/511)
- ![UI] Correct the "SI-Ratio" panel (last values not shown)  [#518](https://github.com/jdemetra/jdplus-main/issues/518)
- ![OTHER] Fix Protobuf transfer of invalid statistical tests

## [3.3.0] - 2024-10-21

### Added

- ![STAT] Add likelihood ratio test for time-varying trading days
- ![STAT] Add combined seasonality tests
- ![STAT] Add visual spectral tests
- ![UI] Add option to specify the length of the combined seasonality tests on last years visual spectral tests

### Changed

- ![STAT] Improve Canova-Hansen tests for trading days and for seasonality (add options and change R interface)

### Fixed

- ![UI] Remove unecessary parameters in xml (X11) [#399](https://github.com/jdemetra/jdplus-main/issues/399)

## [3.2.4] - 2024-07-11

### Fixed

- ![OTHER] Increase staging progress timeout for Maven deployment

## [3.2.3] - 2024-07-11

### Added

- ![UI] Add link to online help documentation [#217](https://github.com/jdemetra/jdplus-main/issues/217)
- ![UI] Add additional output in TramoSeats/X13 [#217](https://github.com/jdemetra/jdplus-main/issues/217)
- ![UI] Add benchmarking results in TramoSeats/X13 output [#289](https://github.com/jdemetra/jdplus-main/issues/289)

### Changed

- ![UI] Replace splash screen with AI-generated image by [@jadoull](https://github.com/jadoull)
- ![UI] Change the layout of SA summaries (TramoSeats/X13) [#262](https://github.com/jdemetra/jdplus-main/issues/262)
- ![UI] Change the handling of the decomposition mode in X11 spec box

### Fixed

- ![STAT] Fix ArrayOutOfBoundsException for edge case in extreme value correction [#368](https://github.com/jdemetra/jdplus-main/issues/368)
- ![IO] Fix encoding of space characters in URI [#254](https://github.com/jdemetra/jdplus-main/issues/254)
- ![IO] Fix parsing of .ods files [#309](https://github.com/jdemetra/jdplus-main/issues/309)
- ![IO] Fix grid parsing when some headers are null [#328](https://github.com/jdemetra/jdplus-main/issues/328)
- ![IO] Fix reading v2 legacy WS when some user defined calendars have fixed and non-fixed coefficients [#183](https://github.com/jdemetra/jdplus-main/issues/183)
- ![IO] Fix SQL queries [#347](https://github.com/jdemetra/jdplus-main/issues/347)
- ![UI] Fix default toolbar and menu [#311](https://github.com/jdemetra/jdplus-main/issues/311)
- ![UI] Fix slow dialog box when opening a file [#313](https://github.com/jdemetra/jdplus-main/issues/313)
- ![UI] Fix option show-provider-nodes cannot be reset between sessions [#292](https://github.com/jdemetra/jdplus-main/issues/292)
- ![UI] Fix missing description field [#291](https://github.com/jdemetra/jdplus-main/issues/291)
- ![UI] Fix "Copy spec. to workspace" button [#228](https://github.com/jdemetra/jdplus-main/issues/228)
- ![UI] Fix NPE in SaBatchUI renderer [#326](https://github.com/jdemetra/jdplus-main/issues/326)
- ![UI] Fix GUI Excel output [#303](https://github.com/jdemetra/jdplus-main/issues/303)
- ![UI] Fix some problems in saving regression effects [#295](https://github.com/jdemetra/jdplus-main/issues/295)
- ![UI] Fix typos in spec dialog boxes
- ![UI] Fix handling of regression variables with lags [#323](https://github.com/jdemetra/jdplus-main/issues/323)
- ![UI] Fix numerical issues in canonical decomposition [#301](https://github.com/jdemetra/jdplus-main/issues/301)
- ![UI] Fix a bug in protobuf translation of TramoSeats results

## [3.2.2] - 2024-03-14

### Added

- ![STAT] Add some kernels in linear filters (trapezoidal...)
- ![STAT] Add output in X13
- ![OTHER] Add more platform-specific packages [#226](https://github.com/jdemetra/jdplus-main/issues/226)
- ![OTHER] Add methods to simplify the serialization of spec files from external tools (R)

### Changed

- ![STAT] Use exact forecasts in X12 (as in J+D 2.x), instead of conditional forecasts (as in FORTRAN)
- ![UI] Modify branding to differentiate from v2
- ![UI] Simplify action enablers [#247](https://github.com/jdemetra/jdplus-main/issues/247)
- ![OTHER] Bump bundled runtime in platform-specific packages to JDK21
- ![OTHER] Improve the output dictionaries for the main algorithms

### Fixed

- ![STAT] Correct the computation of the likelihood in robust augmented Kalman filter in case of missing values
- ![STAT] Complete Seats computed by the Kalman smoother (add SA series)
- ![UI] Fix NPE when exporting image to the clipboard [#216](https://github.com/jdemetra/jdplus-main/issues/216)
- ![UI] Fix split-into-yearly-components action [#145](https://github.com/jdemetra/jdplus-main/issues/145)
- ![UI] Fix configure action [#215](https://github.com/jdemetra/jdplus-main/issues/215)
- ![UI] Fix drag&drop from Excel [#197](https://github.com/jdemetra/jdplus-main/issues/197)
- ![UI] Fix typo in "Kruskal-Wallis" [#203](https://github.com/jdemetra/jdplus-main/issues/203)
- ![UI] Fix missing chart export to SVG [#238](https://github.com/jdemetra/jdplus-main/issues/238)
- ![OTHER] Fix shifts in csv output

## [3.2.1] - 2023-12-07

### Added

- ![STAT] Provide additional bias correction in X11 (log-additive decomposition)

### Fixed

- ![STAT] Provide missing final seasonal filter in X11
- ![STAT] Fix sigma vector in the X11 specification box
- ![UI] Fix missing default SA specification in the launching of the GUI
- ![UI] Fix missing local menu actions

## [3.2.0] - 2023-11-23

### Added

- ![STAT] Generate forecasts in univariate state space models
- ![OTHER] Add R facilities for time series providers

### Changed

- ![STAT] Move seasonal component from incubator to main
- ![OTHER] Set explicit declaration of extension points
- ![OTHER] Set explicit declaration of interchangeable processors

### Fixed

- ![STAT] Fix TsData aggregation on limited data
- ![STAT] Correct raw figures for trading days effects
- ![UI] Fix action IDs to prevent conflicts
- ![IO] Fix date format in multi-document export to VTable CSV [#156](https://github.com/jdemetra/jdplus-main/issues/156)

## [3.1.1] - 2023-10-11

### Fixed

- ![UI] Fix startup options that fail with bundled JRE

## [3.1.0] - 2023-10-11

### Added

- ![STAT] Add Poisson distribution
- ![OTHER] Serialize High-frequency series (modelling part)
- ![OTHER] Add auxiliary functions to simplify the use of JD+ from R
- ![OTHER] Add specifications and auxiliary functions for linear filters
- ![OTHER] Add default modelling for seasonal adjustment (STL...)
- ![OTHER] Add handling of time varying trading days
- ![UI] Add export of SA documents to Excel

### Changed

- ![UI] Modify menus for reference specifications

### Fixed

- ![STAT] Correct deviances in diffuse likelihood
- ![STAT] Correct covariance of ARMA parameters in models with quasi-unit roots in AR
- ![UI] Save correctly modified multiprocessing
- ![UI] Fix non-removable star on data source nodes
- ![IO] Fix NPE in grid reader when header is null

## [3.0.2] - 2023-06-14

### Changed

- ![OTHER] DeepSelect instead of Select to read MetaData with "." in key
- ![UI] Change DataSourceProviderBuddy signature to broaden use

### Fixed

- ![STAT] Correct forecasts/backcasts in the Burman algorithm (SEATS)
- ![STAT] Implement X11 without seasonal component
- ![STAT] Correct Tramo outliers detection with missing values
- ![UI] Fix missing provider info in property sheet
- ![UI] Fix missing icons in providers

## [3.0.1] - 2023-05-11

This is a **patch release** of JDemetra+ v3.0.1.  
Its sole purpose is to simplify the installation by providing Windows-specific binaries in addition to the platform-independent packages.
These binaries are self-sufficient and therefore don't require Java anymore.

Install instructions are available at https://github.com/jdemetra/jdplus-main#installing.

### Added

- ![OTHER] Add Windows binaries to release

## [3.0.0] - 2023-05-02

This is the **initial release** of JDemetra+ v3.0.0.  
[Java SE 17 or later](https://whichjdk.com/) version is required to run it.

### Added

- Initial release

[Unreleased]: https://github.com/jdemetra/jd3-main/compare/v3.10.0...HEAD
[3.10.0]: https://github.com/jdemetra/jd3-main/compare/v3.9.0...v3.10.0
[3.9.0]: https://github.com/jdemetra/jd3-main/compare/v3.8.0...v3.9.0
[3.8.0]: https://github.com/jdemetra/jd3-main/compare/v3.7.1...v3.8.0
[3.7.1]: https://github.com/jdemetra/jd3-main/compare/v3.7.0...v3.7.1
[3.7.0]: https://github.com/jdemetra/jd3-main/compare/v3.6.0...v3.7.0
[3.6.0]: https://github.com/jdemetra/jd3-main/compare/v3.5.1...v3.6.0
[3.5.1]: https://github.com/jdemetra/jd3-main/compare/v3.5.0...v3.5.1
[3.5.0]: https://github.com/jdemetra/jd3-main/compare/v3.4.0...v3.5.0
[3.4.0]: https://github.com/jdemetra/jd3-main/compare/v3.3.0...v3.4.0
[3.3.0]: https://github.com/jdemetra/jd3-main/compare/v3.2.4...v3.3.0
[3.2.4]: https://github.com/jdemetra/jd3-main/compare/v3.2.3...v3.2.4
[3.2.3]: https://github.com/jdemetra/jd3-main/compare/v3.2.2...v3.2.3
[3.2.2]: https://github.com/jdemetra/jd3-main/compare/v3.2.1...v3.2.2
[3.2.1]: https://github.com/jdemetra/jd3-main/compare/v3.2.0...v3.2.1
[3.2.0]: https://github.com/jdemetra/jd3-main/compare/v3.1.1...v3.2.0
[3.1.1]: https://github.com/jdemetra/jd3-main/compare/v3.1.0...v3.1.1
[3.1.0]: https://github.com/jdemetra/jd3-main/compare/v3.0.2...v3.1.0
[3.0.2]: https://github.com/jdemetra/jd3-main/compare/v3.0.1...v3.0.2
[3.0.1]: https://github.com/jdemetra/jd3-main/compare/v3.0.0...v3.0.1
[3.0.0]: https://github.com/jdemetra/jd3-main/releases/tag/v3.0.0
[IO]: https://img.shields.io/badge/-IO-F813F7
[OTHER]: https://img.shields.io/badge/-OTHER-e4e669
[STAT]: https://img.shields.io/badge/-STAT-068C09
[UI]: https://img.shields.io/badge/-UI-5319E7
