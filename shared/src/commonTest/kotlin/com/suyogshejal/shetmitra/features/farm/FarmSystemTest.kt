package com.suyogshejal.shetmitra.features.farm

import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.database.AppDatabaseFoundation
import com.suyogshejal.shetmitra.core.database.AppMetadataStore
import com.suyogshejal.shetmitra.core.database.DatabaseConfig
import com.suyogshejal.shetmitra.core.database.FarmStore
import com.suyogshejal.shetmitra.core.database.InMemoryAppMetadataStore
import com.suyogshejal.shetmitra.core.database.InMemoryFarmStore
import com.suyogshejal.shetmitra.core.database.InMemoryPendingOperationStore
import com.suyogshejal.shetmitra.core.database.MutexTransactionRunner
import com.suyogshejal.shetmitra.core.database.PendingOperationStore
import com.suyogshejal.shetmitra.core.database.TransactionRunner
import com.suyogshejal.shetmitra.features.farm.data.FarmRepository
import com.suyogshejal.shetmitra.features.farm.domain.ApplicationMethod
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.ComparisonIncompatibilityReason
import com.suyogshejal.shetmitra.features.farm.domain.ComparisonResult
import com.suyogshejal.shetmitra.features.farm.domain.CropCatalog
import com.suyogshejal.shetmitra.features.farm.domain.CropObservation
import com.suyogshejal.shetmitra.features.farm.domain.CropProgressPhoto
import com.suyogshejal.shetmitra.features.farm.domain.CropStage
import com.suyogshejal.shetmitra.features.farm.domain.CropStagePolicy
import com.suyogshejal.shetmitra.features.farm.domain.CropType
import com.suyogshejal.shetmitra.features.farm.domain.CycleKind
import com.suyogshejal.shetmitra.features.farm.domain.CycleStatus
import com.suyogshejal.shetmitra.features.farm.domain.EstablishmentStatus
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseCategory
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseSession
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecord
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecordType
import com.suyogshejal.shetmitra.features.farm.domain.SprayDosageBasis
import com.suyogshejal.shetmitra.features.farm.domain.SprayDosageCalculator
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerCatalog
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerProductEntry
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityCalculator
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationDurationUnit
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationMethod
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationSession
import com.suyogshejal.shetmitra.features.farm.domain.WaterSource
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityUnit
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerSession
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerType
import com.suyogshejal.shetmitra.features.farm.domain.LifecycleStrategy
import com.suyogshejal.shetmitra.features.farm.domain.ObservationCategory
import com.suyogshejal.shetmitra.features.farm.domain.ObservationSeverity
import com.suyogshejal.shetmitra.features.farm.domain.ObservationStatus
import com.suyogshejal.shetmitra.features.farm.domain.PhotoCategory
import com.suyogshejal.shetmitra.features.farm.domain.SeasonComparisonEngine
import com.suyogshejal.shetmitra.features.farm.domain.SprayCategory
import com.suyogshejal.shetmitra.features.farm.domain.SprayProductEntry
import com.suyogshejal.shetmitra.features.farm.domain.SprayProductUnit
import com.suyogshejal.shetmitra.features.farm.domain.SprayPurpose
import com.suyogshejal.shetmitra.features.farm.domain.SpraySession
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FarmTestDispatchers : DispatcherProvider {
    override val main: CoroutineDispatcher = Dispatchers.Unconfined
    override val io: CoroutineDispatcher = Dispatchers.Unconfined
    override val default: CoroutineDispatcher = Dispatchers.Unconfined
}

private class FakeFarmDatabase : AppDatabaseFoundation {
    override val config: DatabaseConfig = DatabaseConfig()
    override val transactionRunner: TransactionRunner = MutexTransactionRunner()
    override val metadataStore: AppMetadataStore = InMemoryAppMetadataStore()
    override val pendingOperationStore: PendingOperationStore = InMemoryPendingOperationStore()
    override val farmStore: FarmStore = InMemoryFarmStore()
}

class FarmSystemTest {

    @Test
    fun farmAndPlotCrudWithArchiveRestore() = runBlocking {
        val db = FakeFarmDatabase()
        val repo = FarmRepository(db)

        val farmRes = repo.saveFarm(
            ownerUid = "user-1",
            name = "Shivar Farm",
            location = "Nashik",
            totalArea = 10.0,
            areaUnit = AreaUnit.ACRE,
            nowMs = 1000L,
        )
        assertTrue(farmRes is AppResult.Success)
        val farm = farmRes.data

        val plot1 = (repo.savePlot(farmId = farm.id, name = "Plot A", area = 4.0, areaUnit = AreaUnit.ACRE, nowMs = 1100L) as AppResult.Success).data
        val plot2 = (repo.savePlot(farmId = farm.id, name = "Plot B", area = 6.0, areaUnit = AreaUnit.ACRE, nowMs = 1200L) as AppResult.Success).data
        assertEquals(2, repo.observePlots(farm.id).first().size)
        assertEquals("Plot A", plot1.name)
        assertEquals("Plot B", plot2.name)

        repo.setFarmArchived(farm.id, archived = true, nowMs = 1300L)
        assertEquals(0, repo.observeFarms(includeArchived = false).first().size)
        assertEquals(1, repo.observeFarms(includeArchived = true).first().size)

        repo.setFarmArchived(farm.id, archived = false, nowMs = 1400L)
        assertEquals(1, repo.observeFarms(includeArchived = false).first().size)
        Unit
    }

    @Test
    fun pomegranateBaharLifecyclePreservesOrchardAndHistory() = runBlocking {
        val db = FakeFarmDatabase()
        val repo = FarmRepository(db)

        val farm = (repo.saveFarm(ownerUid = null, name = "Anar Orchard", location = "Solapur", totalArea = 5.0, areaUnit = AreaUnit.ACRE, nowMs = 1000L) as AppResult.Success).data
        val plot = (repo.savePlot(farmId = farm.id, name = "North Block", area = 2.0, areaUnit = AreaUnit.ACRE, nowMs = 1100L) as AppResult.Success).data

        val (est, bahar1) = (repo.createEstablishmentWithInitialCycle(
            farmId = farm.id,
            plotId = plot.id,
            cropType = CropType.POMEGRANATE,
            variety = "Bhagwa",
            cultivationArea = 2.0,
            areaUnit = AreaUnit.ACRE,
            initialCycleTitle = "Ambe Bahar 2025",
            nowMs = 1200L,
        ) as AppResult.Success).data

        assertEquals(LifecycleStrategy.BAHAR_CONTINUOUS, est.lifecycleStrategy)
        assertEquals(CycleKind.BAHAR, bahar1.cycleKind)
        assertEquals(1, bahar1.cycleNumber)

        repo.addRecord(
            FarmRecord(
                id = "r1",
                establishmentId = est.id,
                cycleId = bahar1.id,
                plotId = plot.id,
                recordType = FarmRecordType.FERTILIZER,
                title = "Basal NPK",
                occurredAtEpochMs = 1300L,
                amount = 4000.0,
                createdAtEpochMs = 1300L,
                updatedAtEpochMs = 1300L,
            ),
        )

        repo.completeCycle(est, bahar1.id, nowMs = 1400L)
        val estAfterComplete = repo.observeEstablishments(farm.id).first().first()
        assertEquals(EstablishmentStatus.ACTIVE, estAfterComplete.status)

        val bahar2 = (repo.startNextCycle(estAfterComplete, listOf(bahar1.copy(status = CycleStatus.COMPLETED)), "Mrig Bahar 2026", nowMs = 1500L) as AppResult.Success).data
        assertEquals(CycleKind.BAHAR, bahar2.cycleKind)
        assertEquals(2, bahar2.cycleNumber)
        assertEquals(bahar1.id, bahar2.parentCycleId)
        assertEquals(1, repo.observeRecords(bahar1.id).first().size)
        Unit
    }

    @Test
    fun sugarcanePlantCropAndRatoonLinkageAndComparisonGuards() = runBlocking {
        val db = FakeFarmDatabase()
        val repo = FarmRepository(db)

        val farm = (repo.saveFarm(ownerUid = null, name = "Oos Farm", location = "Kolhapur", totalArea = 4.0, areaUnit = AreaUnit.ACRE, nowMs = 1000L) as AppResult.Success).data
        val plot = (repo.savePlot(farmId = farm.id, name = "River Plot", area = 2.0, areaUnit = AreaUnit.ACRE, nowMs = 1100L) as AppResult.Success).data

        val (est, plant) = (repo.createEstablishmentWithInitialCycle(
            farmId = farm.id,
            plotId = plot.id,
            cropType = CropType.SUGARCANE,
            variety = "Co 86032",
            cultivationArea = 2.0,
            areaUnit = AreaUnit.ACRE,
            initialCycleTitle = "Plant Crop 2024",
            nowMs = 1200L,
        ) as AppResult.Success).data

        assertEquals(LifecycleStrategy.PLANT_AND_RATOON, est.lifecycleStrategy)
        assertEquals(CycleKind.PLANT_CROP, plant.cycleKind)
        assertEquals(1, plant.cycleNumber)

        val ratoon1 = (repo.startNextCycle(est, listOf(plant), "Ratoon 1", nowMs = 1300L) as AppResult.Success).data
        val ratoon2 = (repo.startNextCycle(est, listOf(plant, ratoon1), "Ratoon 2", nowMs = 1400L) as AppResult.Success).data

        assertEquals(CycleKind.RATOON, ratoon1.cycleKind)
        assertEquals(1, ratoon1.cycleNumber)
        assertEquals(plant.id, ratoon1.parentCycleId)
        assertEquals(2, ratoon2.cycleNumber)
        assertEquals(ratoon1.id, ratoon2.parentCycleId)

        val mixedCompare = (repo.compareSeasons(est, listOf(plant, ratoon1)) as AppResult.Success).data
        assertTrue(mixedCompare is ComparisonResult.Incompatible)
        assertEquals(ComparisonIncompatibilityReason.MIXED_SUGARCANE_PLANT_AND_RATOON, mixedCompare.reason)

        val ratoonCompare = (repo.compareSeasons(est, listOf(ratoon1, ratoon2)) as AppResult.Success).data
        assertTrue(ratoonCompare is ComparisonResult.Ready)
        Unit
    }

    @Test
    fun seasonComparisonComputesRealMetricsAndDistinguishesMissingFromZero() = runBlocking {
        val db = FakeFarmDatabase()
        val repo = FarmRepository(db)

        val farm = (repo.saveFarm(ownerUid = null, name = "Compare Farm", location = "Pune", totalArea = 2.0, areaUnit = AreaUnit.ACRE, nowMs = 1000L) as AppResult.Success).data
        val plot = (repo.savePlot(farmId = farm.id, name = "Plot 1", area = 2.0, areaUnit = AreaUnit.ACRE, nowMs = 1100L) as AppResult.Success).data
        val (est, bahar1) = (repo.createEstablishmentWithInitialCycle(
            farmId = farm.id,
            plotId = plot.id,
            cropType = CropType.POMEGRANATE,
            variety = "Bhagwa",
            cultivationArea = 2.0,
            areaUnit = AreaUnit.ACRE,
            initialCycleTitle = "Bahar 1",
            nowMs = 1200L,
        ) as AppResult.Success).data
        val bahar2 = (repo.startNextCycle(est, listOf(bahar1), "Bahar 2", nowMs = 1300L) as AppResult.Success).data

        repo.addRecord(FarmRecord("e1", est.id, bahar1.id, plot.id, FarmRecordType.LABOUR, "Pruning", occurredAtEpochMs = 1310L, amount = 3000.0, createdAtEpochMs = 1310L, updatedAtEpochMs = 1310L))
        repo.addRecord(FarmRecord("e2", est.id, bahar1.id, plot.id, FarmRecordType.SPRAY, "Fungicide", occurredAtEpochMs = 1320L, amount = 2000.0, createdAtEpochMs = 1320L, updatedAtEpochMs = 1320L))
        repo.addRecord(FarmRecord("h1", est.id, bahar1.id, plot.id, FarmRecordType.HARVEST, "Batch 1", occurredAtEpochMs = 1330L, harvestKg = 1000.0, unitPrice = 80.0, createdAtEpochMs = 1330L, updatedAtEpochMs = 1330L))

        // Bahar 2 has explicit 0.0 expense and no harvest yet (missing revenue/yield)
        repo.addRecord(FarmRecord("e3", est.id, bahar2.id, plot.id, FarmRecordType.EXPENSE, "Zero check", occurredAtEpochMs = 1340L, amount = 0.0, createdAtEpochMs = 1340L, updatedAtEpochMs = 1340L))

        val res = (repo.compareSeasons(est, listOf(bahar1, bahar2)) as AppResult.Success).data as ComparisonResult.Ready
        val m1 = res.seasons[0]
        val m2 = res.seasons[1]

        assertEquals(5000.0, m1.totalExpense)
        assertEquals(2500.0, m1.costPerAcre)
        assertEquals(1000.0, m1.totalHarvestKg)
        assertEquals(500.0, m1.yieldPerAcreKg)
        assertEquals(80000.0, m1.totalRevenue)
        assertEquals(80.0, m1.avgSellingPricePerKg)
        assertEquals(75000.0, m1.netProfitOrLoss)
        assertEquals(3000.0, m1.labourCost)
        assertEquals(2000.0, m1.sprayCost)
        assertNull(m1.fertilizerCost)

        assertEquals(0.0, m2.totalExpense)
        assertNull(m2.totalHarvestKg)
        assertNull(m2.totalRevenue)
        assertNull(m2.netProfitOrLoss)

        val singleCycleGuard = SeasonComparisonEngine.compare(est, listOf(bahar1), emptyMap())
        assertTrue(singleCycleGuard is ComparisonResult.Incompatible)
        assertEquals(ComparisonIncompatibilityReason.FEWER_THAN_TWO_CYCLES, singleCycleGuard.reason)
        Unit
    }

    @Test
    fun customCropAndCustomVarietyPersistForReuse() = runBlocking {
        val db = FakeFarmDatabase()
        val repo = FarmRepository(db)

        val farm = (repo.saveFarm(ownerUid = null, name = "My Farm", location = "", totalArea = 5.0, areaUnit = AreaUnit.ACRE, nowMs = 1000L) as AppResult.Success).data
        val plot = (repo.savePlot(farmId = farm.id, name = "Main Plot", area = 5.0, areaUnit = AreaUnit.ACRE, nowMs = 1100L) as AppResult.Success).data

        repo.saveCustomCrop("Dragon Fruit")
        repo.saveCustomVariety("custom_dragon fruit", "Jumbo Red")

        val (est, _) = (repo.createEstablishmentWithInitialCycle(
            farmId = farm.id,
            plotId = plot.id,
            cropType = CropType.OTHER,
            cropCatalogId = "custom_dragon fruit",
            cropName = "Dragon Fruit",
            variety = "Jumbo Red",
            cultivationArea = 1.5,
            areaUnit = AreaUnit.ACRE,
            initialCycleTitle = "Season 1",
            nowMs = 1200L,
        ) as AppResult.Success).data

        assertEquals("Dragon Fruit", est.cropName)
        assertEquals("Jumbo Red", est.variety)
        assertEquals(listOf("Dragon Fruit"), repo.getCustomCropsSnapshot())
        assertEquals(listOf("Jumbo Red"), repo.getCustomVarietiesSnapshot("custom_dragon fruit"))
        Unit
    }

    @Test
    fun cropSearchMatchesTransliteratedRegionalAndEnglishNames() {
        fun search(q: String): List<String> = CropCatalog.items
            .filter { CropCatalog.matchesQuery(it, it.englishName, q) }
            .map { it.id }

        assertEquals(listOf("pomegranate"), search("dalimb"))
        assertEquals(listOf("pomegranate"), search("anar"))
        assertEquals(listOf("sugarcane"), search("us"))
        assertEquals(listOf("sugarcane"), search("oos"))
        assertEquals(listOf("sugarcane"), search("ganna"))
        assertEquals(listOf("grapes"), search("drakshe"))
        assertEquals(listOf("grapes"), search("angoor"))
        assertEquals(listOf("wheat"), search("gehu"))
        assertEquals(listOf("wheat"), search("gahu"))
        assertEquals(listOf("banana"), search("keli"))
        assertEquals(listOf("cotton"), search("kapus"))
        assertTrue(CropCatalog.matchesVarietyQuery("Co 86032 (Nira)", "co86032"))
    }

    @Test
    fun fertilizerAndSprayLinkSingleExpenseWithoutDoubleCountingAndPreserveCycles() = runBlocking {
        val db = FakeFarmDatabase()
        val repo = FarmRepository(db)

        val farm = (repo.saveFarm(ownerUid = null, name = "Test Farm", location = "Pune", totalArea = 5.0, areaUnit = AreaUnit.ACRE, nowMs = 1000L) as AppResult.Success).data
        val plot = (repo.savePlot(farmId = farm.id, name = "Plot 1", area = 2.0, areaUnit = AreaUnit.ACRE, nowMs = 1100L) as AppResult.Success).data
        val (est, bahar1) = (repo.createEstablishmentWithInitialCycle(
            farmId = farm.id,
            plotId = plot.id,
            cropType = CropType.POMEGRANATE,
            cropCatalogId = "pomegranate",
            cropName = "Pomegranate",
            variety = "Bhagwa",
            cultivationArea = 2.0,
            areaUnit = AreaUnit.ACRE,
            initialCycleTitle = "Bahar 1",
            nowMs = 1200L,
        ) as AppResult.Success).data

        // Configurable crop stages
        assertTrue(CropStage.ETHREL_DEFOLIATION in CropStagePolicy.stagesFor(CropType.POMEGRANATE))
        assertTrue(CropStage.TILLERING in CropStagePolicy.stagesFor(CropType.SUGARCANE))

        // Progress photo
        val photo = CropProgressPhoto(
            id = "ph1",
            establishmentId = est.id,
            cycleId = bahar1.id,
            plotId = plot.id,
            localFilePath = "/tmp/crop1.jpg",
            photoDateEpochMs = 1250L,
            cropStage = CropStage.FLOWERING,
            category = PhotoCategory.FLOWERING,
            notes = "Good flowering",
            createdAtEpochMs = 1250L,
            updatedAtEpochMs = 1250L,
        )
        repo.saveProgressPhoto(photo)
        assertEquals(1, repo.observeProgressPhotos(bahar1.id).first().size)

        // Multi-product fertilizer session
        val fert = FertilizerSession(
            id = "fert1",
            establishmentId = est.id,
            cycleId = bahar1.id,
            plotId = plot.id,
            appliedAtEpochMs = 1300L,
            appliedArea = 2.0,
            areaUnit = AreaUnit.ACRE,
            applicationMethod = ApplicationMethod.DRIP_FERTIGATION,
            products = listOf(
                FertilizerProductEntry("fp1", "fert1", "19:19:19 NPK", FertilizerType.CHEMICAL, "Mahadhan", 10.0, FertilizerQuantityUnit.KG, 1200.0),
                FertilizerProductEntry("fp2", "fert1", "Humic Acid", FertilizerType.ORGANIC, "", 2.0, FertilizerQuantityUnit.LITER, 500.0),
            ),
            productCostTotal = 1700.0,
            labourCost = 300.0,
            totalExpense = 2000.0,
            createdAtEpochMs = 1300L,
            updatedAtEpochMs = 1300L,
        )
        repo.saveFertilizerSession(fert)
        assertEquals(1, repo.observeFertilizerSessions(bahar1.id).first().size)
        assertEquals(1, repo.observeRecords(bahar1.id).first().size)
        assertEquals(2000.0, repo.observeRecords(bahar1.id).first().first().amount)

        // Updating fertilizer session must NOT duplicate linked expense
        repo.saveFertilizerSession(fert.copy(totalExpense = 2500.0, updatedAtEpochMs = 1350L))
        assertEquals(1, repo.observeRecords(bahar1.id).first().size)
        assertEquals(2500.0, repo.observeRecords(bahar1.id).first().first().amount)

        // Observation + linked Spray session
        val obs = CropObservation(
            id = "obs1",
            establishmentId = est.id,
            cycleId = bahar1.id,
            plotId = plot.id,
            observedAtEpochMs = 1400L,
            category = ObservationCategory.PEST,
            title = "Thrips noticed",
            severity = ObservationSeverity.MEDIUM,
            status = ObservationStatus.OPEN,
            createdAtEpochMs = 1400L,
            updatedAtEpochMs = 1400L,
        )
        repo.saveObservation(obs)

        val spray = SpraySession(
            id = "spr1",
            establishmentId = est.id,
            cycleId = bahar1.id,
            plotId = plot.id,
            appliedAtEpochMs = 1500L,
            purpose = SprayPurpose.PEST_CONTROL,
            targetName = "Thrips",
            linkedObservationId = obs.id,
            waterVolumeLiters = 200.0,
            appliedArea = 2.0,
            areaUnit = AreaUnit.ACRE,
            applicationMethod = ApplicationMethod.FOLIAR,
            preHarvestIntervalDays = 7,
            reEntryIntervalHours = 12,
            products = listOf(
                SprayProductEntry("sp1", "spr1", "Spinosad", "", SprayCategory.INSECTICIDE, "Spinosad 45% SC", 75.0, SprayProductUnit.ML, 900.0),
            ),
            totalExpense = 900.0,
            createdAtEpochMs = 1500L,
            updatedAtEpochMs = 1500L,
        )
        repo.saveSpraySession(spray)
        assertEquals(2, repo.observeRecords(bahar1.id).first().size)

        // Delete fertilizer session removes linked expense cleanly
        repo.deleteFertilizerSession("fert1", nowMs = 1600L)
        assertEquals(1, repo.observeRecords(bahar1.id).first().size)
        assertEquals("spr1", repo.observeRecords(bahar1.id).first().first().sourceSessionId)
        Unit
    }

    @Test
    fun fertilizerQuantityCalculatorHandlesBagsQuintalsAndIncompatibleUnits() {
        val urea = FertilizerProductEntry("1", "s1", "Urea", FertilizerType.CHEMICAL, "", 2.0, FertilizerQuantityUnit.BAG, bagWeightKg = 50.0)
        val dap = FertilizerProductEntry("2", "s1", "DAP", FertilizerType.CHEMICAL, "", 1.0, FertilizerQuantityUnit.BAG, bagWeightKg = 50.0)
        val potash = FertilizerProductEntry("3", "s1", "Potash", FertilizerType.CHEMICAL, "", 1.0, FertilizerQuantityUnit.BAG, bagWeightKg = 50.0)
        val humic = FertilizerProductEntry("4", "s1", "Humic Acid", FertilizerType.BIOFERTILIZER, "", 2.5, FertilizerQuantityUnit.LITER)
        val custom = FertilizerProductEntry("5", "s1", "Bio Granules", FertilizerType.ORGANIC, "", 3.0, FertilizerQuantityUnit.OTHER, customUnitLabel = "bucket")

        val massOnly = FertilizerQuantityCalculator.summarize(listOf(urea, dap, potash))
        assertEquals(200.0, massOnly.totalMassKg)
        assertEquals(2.0, massOnly.totalMassQuintals)
        assertNull(massOnly.totalVolumeLiters)

        val mixed = FertilizerQuantityCalculator.summarize(listOf(urea, dap, potash, humic, custom))
        assertEquals(200.0, mixed.totalMassKg)
        assertEquals(2.0, mixed.totalMassQuintals)
        assertEquals(2.5, mixed.totalVolumeLiters)
        assertEquals(3.0, mixed.otherTotalsByUnit["bucket"])

        assertEquals(150.0, FertilizerQuantityCalculator.toMassKg(1.5, FertilizerQuantityUnit.QUINTAL))
        assertEquals(0.5, FertilizerQuantityCalculator.toMassKg(500.0, FertilizerQuantityUnit.GRAM))
        assertNull(FertilizerQuantityCalculator.toMassKg(0.0, FertilizerQuantityUnit.KG))
        assertTrue(FertilizerCatalog.items.any { it.englishName.contains("Urea") })
    }

    @Test
    fun sprayDosageCalculatorComputesPerTankPerLiterAndPerAcre() {
        val perTank = SprayDosageCalculator.calculate(
            basis = SprayDosageBasis.PER_TANK,
            dosageValue = 30.0,
            dosageUnit = SprayProductUnit.ML,
            waterLiters = 0.0,
            tankCapacityLiters = 15.0,
            tankCount = 4,
            sprayArea = 2.0,
            unitLabel = "ml",
            waterWord = "water",
            tankWord = "tank",
            areaWord = "acre",
        )
        assertTrue(perTank.isValid)
        assertEquals(120.0, perTank.productQty)
        assertEquals(60.0, perTank.waterLiters)

        val perLiter = SprayDosageCalculator.calculate(
            basis = SprayDosageBasis.PER_LITER,
            dosageValue = 2.5,
            dosageUnit = SprayProductUnit.GRAM,
            waterLiters = 100.0,
            tankCapacityLiters = 15.0,
            tankCount = 4,
            sprayArea = 2.0,
            unitLabel = "g",
            waterWord = "water",
            tankWord = "tank",
            areaWord = "acre",
        )
        assertTrue(perLiter.isValid)
        assertEquals(250.0, perLiter.productQty)
        assertEquals(100.0, perLiter.waterLiters)

        val perAcre = SprayDosageCalculator.calculate(
            basis = SprayDosageBasis.PER_ACRE,
            dosageValue = 500.0,
            dosageUnit = SprayProductUnit.ML,
            waterLiters = 0.0,
            tankCapacityLiters = 15.0,
            tankCount = 4,
            sprayArea = 2.5,
            unitLabel = "ml",
            waterWord = "water",
            tankWord = "tank",
            areaWord = "acre",
        )
        assertTrue(perAcre.isValid)
        assertEquals(1250.0, perAcre.productQty)
    }

    @Test
    fun irrigationSessionSaveEditDeleteAndNoDuplicateExpense() = runBlocking {
        val db = FakeFarmDatabase()
        val repo = FarmRepository(db)

        val initial = IrrigationSession(
            id = "irr_1",
            establishmentId = "est_1",
            cycleId = "cycle_1",
            plotId = "plot_1",
            irrigatedAtEpochMs = 1_700_000_000_000L,
            method = IrrigationMethod.OTHER,
            customMethod = "Subsurface Drip",
            waterSource = WaterSource.OTHER,
            customWaterSource = "Community Tank",
            durationValue = 2.0,
            durationUnit = IrrigationDurationUnit.HOURS,
            irrigatedArea = 2.5,
            areaUnit = AreaUnit.ACRE,
            expense = 450.0,
            notes = "Morning cycle",
            photoUri = "/tmp/p1.webp\n/tmp/p2.webp",
            createdAtEpochMs = 1_700_000_000_000L,
            updatedAtEpochMs = 1_700_000_000_000L,
        )
        assertTrue(repo.saveIrrigationSession(initial).isSuccess)
        val savedList = repo.observeIrrigationSessions("cycle_1").first()
        assertEquals(1, savedList.size)
        assertEquals("Subsurface Drip", savedList.first().customMethod)
        assertEquals(2, savedList.first().photoUris.size)

        val recordsAfterSave = repo.observeRecords("cycle_1").first()
        assertEquals(1, recordsAfterSave.size)
        assertEquals(FarmRecordType.IRRIGATION, recordsAfterSave.first().recordType)
        assertEquals(450.0, recordsAfterSave.first().amount)

        val updated = initial.copy(
            durationValue = 45.0,
            durationUnit = IrrigationDurationUnit.MINUTES,
            expense = 600.0,
            updatedAtEpochMs = 1_700_000_010_000L,
        )
        assertTrue(repo.saveIrrigationSession(updated).isSuccess)
        val updatedList = repo.observeIrrigationSessions("cycle_1").first()
        assertEquals(1, updatedList.size)
        assertEquals(IrrigationDurationUnit.MINUTES, updatedList.first().durationUnit)
        assertEquals(45.0, updatedList.first().durationValue)

        val recordsAfterEdit = repo.observeRecords("cycle_1").first()
        assertEquals(1, recordsAfterEdit.size)
        assertEquals(600.0, recordsAfterEdit.first().amount)

        assertTrue(repo.deleteIrrigationSession("irr_1", 1_700_000_020_000L).isSuccess)
        assertTrue(repo.observeIrrigationSessions("cycle_1").first().isEmpty())
        assertTrue(repo.observeRecords("cycle_1").first().isEmpty())
    }

    @Test
    fun expenseSessionSupportsCropAndGeneralFarmWithoutDoubleCounting() = runBlocking {
        val db = FakeFarmDatabase()
        val repo = FarmRepository(db)

        val cropExpense = ExpenseSession(
            id = "exp_1",
            farmId = "farm_1",
            establishmentId = "est_1",
            cycleId = "cycle_1",
            plotId = "plot_1",
            occurredAtEpochMs = 1_700_000_000_000L,
            category = ExpenseCategory.OTHER,
            customCategory = "Drip Repair",
            amount = 750.0,
            notes = "Replaced main valve",
            photoUri = "/tmp/e1.webp\n/tmp/e2.webp\n/tmp/e3.webp",
            createdAtEpochMs = 1_700_000_000_000L,
            updatedAtEpochMs = 1_700_000_000_000L,
        )
        assertTrue(repo.saveExpenseSession(cropExpense).isSuccess)
        assertEquals(1, repo.observeExpenseSessionsByFarm("farm_1").first().size)
        assertEquals(1, repo.observeExpenseSessionsByCycle("cycle_1").first().size)
        assertEquals(3, repo.observeExpenseSessionsByCycle("cycle_1").first().first().photoUris.size)
        assertEquals(1, repo.observeRecords("cycle_1").first().size)
        assertEquals(750.0, repo.observeRecords("cycle_1").first().first().amount)

        // Editing to general farm expense removes linked cycle FarmRecord while keeping farm history
        val editedGeneral = cropExpense.copy(
            establishmentId = null,
            cycleId = null,
            plotId = null,
            category = ExpenseCategory.LABOUR,
            customCategory = "",
            amount = 900.0,
            updatedAtEpochMs = 1_700_000_010_000L,
        )
        assertTrue(repo.saveExpenseSession(editedGeneral).isSuccess)
        assertEquals(1, repo.observeExpenseSessionsByFarm("farm_1").first().size)
        assertEquals(900.0, repo.observeExpenseSessionsByFarm("farm_1").first().first().amount)
        assertTrue(repo.observeExpenseSessionsByCycle("cycle_1").first().isEmpty())
        assertTrue(repo.observeRecords("cycle_1").first().isEmpty())

        assertTrue(repo.deleteExpenseSession("exp_1", 1_700_000_020_000L).isSuccess)
        assertTrue(repo.observeExpenseSessionsByFarm("farm_1").first().isEmpty())
    }
}
