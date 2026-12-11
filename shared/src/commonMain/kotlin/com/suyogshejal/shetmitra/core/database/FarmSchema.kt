package com.suyogshejal.shetmitra.core.database

/**
 * Schema migration v1 -> v2 adding relational Farm, LandPlot, CropEstablishment,
 * ProductionCycle, and FarmRecord tables with foreign keys and composite indexes.
 */
val FARM_MIGRATION_1_TO_2: SchemaMigration = SqlSchemaMigration(
    fromVersion = 1,
    toVersion = 2,
    statements = listOf(
        """
        CREATE TABLE IF NOT EXISTS farms (
            id TEXT PRIMARY KEY NOT NULL,
            owner_uid TEXT,
            name TEXT NOT NULL,
            location TEXT NOT NULL,
            latitude REAL,
            longitude REAL,
            total_area REAL NOT NULL,
            area_unit TEXT NOT NULL,
            notes TEXT NOT NULL DEFAULT '',
            is_archived INTEGER NOT NULL DEFAULT 0,
            created_at_epoch_ms INTEGER NOT NULL,
            updated_at_epoch_ms INTEGER NOT NULL,
            sync_state TEXT NOT NULL DEFAULT 'PENDING_CREATE',
            version INTEGER NOT NULL DEFAULT 1
        );
        """.trimIndent(),
        "CREATE INDEX IF NOT EXISTS idx_farms_archived_updated ON farms(is_archived, updated_at_epoch_ms);",
        """
        CREATE TABLE IF NOT EXISTS land_plots (
            id TEXT PRIMARY KEY NOT NULL,
            farm_id TEXT NOT NULL,
            name TEXT NOT NULL,
            area REAL NOT NULL,
            area_unit TEXT NOT NULL,
            soil_type TEXT NOT NULL DEFAULT '',
            notes TEXT NOT NULL DEFAULT '',
            is_archived INTEGER NOT NULL DEFAULT 0,
            created_at_epoch_ms INTEGER NOT NULL,
            updated_at_epoch_ms INTEGER NOT NULL,
            sync_state TEXT NOT NULL DEFAULT 'PENDING_CREATE',
            version INTEGER NOT NULL DEFAULT 1,
            FOREIGN KEY(farm_id) REFERENCES farms(id) ON DELETE RESTRICT
        );
        """.trimIndent(),
        "CREATE INDEX IF NOT EXISTS idx_plots_farm ON land_plots(farm_id, is_archived);",
        """
        CREATE TABLE IF NOT EXISTS crop_establishments (
            id TEXT PRIMARY KEY NOT NULL,
            farm_id TEXT NOT NULL,
            plot_id TEXT NOT NULL,
            crop_type TEXT NOT NULL,
            variety TEXT NOT NULL,
            cultivation_area REAL NOT NULL,
            area_unit TEXT NOT NULL,
            planted_at_epoch_ms INTEGER NOT NULL,
            lifecycle_strategy TEXT NOT NULL,
            status TEXT NOT NULL,
            notes TEXT NOT NULL DEFAULT '',
            created_at_epoch_ms INTEGER NOT NULL,
            updated_at_epoch_ms INTEGER NOT NULL,
            sync_state TEXT NOT NULL DEFAULT 'PENDING_CREATE',
            version INTEGER NOT NULL DEFAULT 1,
            FOREIGN KEY(farm_id) REFERENCES farms(id) ON DELETE RESTRICT,
            FOREIGN KEY(plot_id) REFERENCES land_plots(id) ON DELETE RESTRICT
        );
        """.trimIndent(),
        "CREATE INDEX IF NOT EXISTS idx_establishments_farm_plot ON crop_establishments(farm_id, plot_id, status);",
        """
        CREATE TABLE IF NOT EXISTS production_cycles (
            id TEXT PRIMARY KEY NOT NULL,
            establishment_id TEXT NOT NULL,
            parent_cycle_id TEXT,
            cycle_kind TEXT NOT NULL,
            cycle_number INTEGER NOT NULL,
            title TEXT NOT NULL,
            started_at_epoch_ms INTEGER NOT NULL,
            ended_at_epoch_ms INTEGER,
            status TEXT NOT NULL,
            notes TEXT NOT NULL DEFAULT '',
            created_at_epoch_ms INTEGER NOT NULL,
            updated_at_epoch_ms INTEGER NOT NULL,
            sync_state TEXT NOT NULL DEFAULT 'PENDING_CREATE',
            version INTEGER NOT NULL DEFAULT 1,
            FOREIGN KEY(establishment_id) REFERENCES crop_establishments(id) ON DELETE RESTRICT,
            FOREIGN KEY(parent_cycle_id) REFERENCES production_cycles(id) ON DELETE RESTRICT
        );
        """.trimIndent(),
        "CREATE INDEX IF NOT EXISTS idx_cycles_est_num ON production_cycles(establishment_id, cycle_number);",
        """
        CREATE TABLE IF NOT EXISTS farm_records (
            id TEXT PRIMARY KEY NOT NULL,
            establishment_id TEXT NOT NULL,
            cycle_id TEXT NOT NULL,
            plot_id TEXT NOT NULL,
            record_type TEXT NOT NULL,
            title TEXT NOT NULL,
            notes TEXT NOT NULL DEFAULT '',
            occurred_at_epoch_ms INTEGER NOT NULL,
            amount REAL,
            quantity REAL,
            unit TEXT,
            harvest_kg REAL,
            unit_price REAL,
            labour_count INTEGER,
            wage_amount REAL,
            worker_ref_id TEXT,
            product_ref_id TEXT,
            equipment_ref_id TEXT,
            payment_ref_id TEXT,
            photo_uri TEXT,
            created_at_epoch_ms INTEGER NOT NULL,
            updated_at_epoch_ms INTEGER NOT NULL,
            sync_state TEXT NOT NULL DEFAULT 'PENDING_CREATE',
            version INTEGER NOT NULL DEFAULT 1,
            FOREIGN KEY(establishment_id) REFERENCES crop_establishments(id) ON DELETE RESTRICT,
            FOREIGN KEY(cycle_id) REFERENCES production_cycles(id) ON DELETE RESTRICT,
            FOREIGN KEY(plot_id) REFERENCES land_plots(id) ON DELETE RESTRICT
        );
        """.trimIndent(),
        "CREATE INDEX IF NOT EXISTS idx_records_cycle_type_date ON farm_records(cycle_id, record_type, occurred_at_epoch_ms);",
    ),
)

val FARM_MIGRATION_2_TO_3: SchemaMigration = SqlSchemaMigration(
    fromVersion = 2,
    toVersion = 3,
    statements = listOf(
        "ALTER TABLE crop_establishments ADD COLUMN crop_catalog_id TEXT NOT NULL DEFAULT '';",
        "ALTER TABLE crop_establishments ADD COLUMN crop_name TEXT NOT NULL DEFAULT '';",
    ),
)

val DEFAULT_DATABASE_MIGRATIONS: List<SchemaMigration> = listOf(
    FARM_MIGRATION_1_TO_2,
    FARM_MIGRATION_2_TO_3,
)
