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

val FARM_MIGRATION_3_TO_4: SchemaMigration = SqlSchemaMigration(
    fromVersion = 3,
    toVersion = 4,
    statements = listOf(
        "ALTER TABLE farm_records ADD COLUMN source_session_id TEXT;",
        "CREATE INDEX IF NOT EXISTS idx_records_source_session ON farm_records(source_session_id);",
        """
        CREATE TABLE IF NOT EXISTS crop_progress_photos (
            id TEXT PRIMARY KEY NOT NULL,
            establishment_id TEXT NOT NULL,
            cycle_id TEXT NOT NULL,
            plot_id TEXT NOT NULL,
            local_file_path TEXT NOT NULL,
            photo_date_epoch_ms INTEGER NOT NULL,
            crop_stage TEXT NOT NULL,
            category TEXT NOT NULL,
            notes TEXT NOT NULL DEFAULT '',
            latitude REAL,
            longitude REAL,
            observation_id TEXT,
            created_at_epoch_ms INTEGER NOT NULL,
            updated_at_epoch_ms INTEGER NOT NULL,
            sync_state TEXT NOT NULL DEFAULT 'PENDING_CREATE',
            version INTEGER NOT NULL DEFAULT 1,
            FOREIGN KEY(establishment_id) REFERENCES crop_establishments(id) ON DELETE RESTRICT,
            FOREIGN KEY(cycle_id) REFERENCES production_cycles(id) ON DELETE RESTRICT,
            FOREIGN KEY(plot_id) REFERENCES land_plots(id) ON DELETE RESTRICT
        );
        """.trimIndent(),
        "CREATE INDEX IF NOT EXISTS idx_photos_cycle_date ON crop_progress_photos(cycle_id, photo_date_epoch_ms);",
        """
        CREATE TABLE IF NOT EXISTS fertilizer_sessions (
            id TEXT PRIMARY KEY NOT NULL,
            establishment_id TEXT NOT NULL,
            cycle_id TEXT NOT NULL,
            plot_id TEXT NOT NULL,
            applied_at_epoch_ms INTEGER NOT NULL,
            applied_area REAL NOT NULL,
            area_unit TEXT NOT NULL,
            application_method TEXT NOT NULL,
            notes TEXT NOT NULL DEFAULT '',
            product_cost_total REAL,
            labour_cost REAL,
            other_cost REAL,
            total_expense REAL,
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
        "CREATE INDEX IF NOT EXISTS idx_fert_cycle_date ON fertilizer_sessions(cycle_id, applied_at_epoch_ms);",
        """
        CREATE TABLE IF NOT EXISTS fertilizer_products (
            id TEXT PRIMARY KEY NOT NULL,
            session_id TEXT NOT NULL,
            product_name TEXT NOT NULL,
            fertilizer_type TEXT NOT NULL,
            brand TEXT NOT NULL DEFAULT '',
            quantity REAL NOT NULL,
            quantity_unit TEXT NOT NULL,
            product_cost REAL,
            FOREIGN KEY(session_id) REFERENCES fertilizer_sessions(id) ON DELETE CASCADE
        );
        """.trimIndent(),
        "CREATE INDEX IF NOT EXISTS idx_fert_prod_session ON fertilizer_products(session_id);",
        """
        CREATE TABLE IF NOT EXISTS spray_sessions (
            id TEXT PRIMARY KEY NOT NULL,
            establishment_id TEXT NOT NULL,
            cycle_id TEXT NOT NULL,
            plot_id TEXT NOT NULL,
            applied_at_epoch_ms INTEGER NOT NULL,
            purpose TEXT NOT NULL,
            target_name TEXT NOT NULL DEFAULT '',
            linked_observation_id TEXT,
            water_volume_liters REAL,
            applied_area REAL NOT NULL,
            area_unit TEXT NOT NULL,
            application_method TEXT NOT NULL,
            pre_harvest_interval_days INTEGER,
            re_entry_interval_hours INTEGER,
            label_reference TEXT NOT NULL DEFAULT '',
            safety_notes TEXT NOT NULL DEFAULT '',
            product_cost_total REAL,
            labour_cost REAL,
            other_cost REAL,
            total_expense REAL,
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
        "CREATE INDEX IF NOT EXISTS idx_spray_cycle_date ON spray_sessions(cycle_id, applied_at_epoch_ms);",
        """
        CREATE TABLE IF NOT EXISTS spray_products (
            id TEXT PRIMARY KEY NOT NULL,
            session_id TEXT NOT NULL,
            product_name TEXT NOT NULL,
            brand TEXT NOT NULL DEFAULT '',
            category TEXT NOT NULL,
            active_ingredient TEXT NOT NULL DEFAULT '',
            quantity REAL NOT NULL,
            quantity_unit TEXT NOT NULL,
            product_cost REAL,
            FOREIGN KEY(session_id) REFERENCES spray_sessions(id) ON DELETE CASCADE
        );
        """.trimIndent(),
        "CREATE INDEX IF NOT EXISTS idx_spray_prod_session ON spray_products(session_id);",
        """
        CREATE TABLE IF NOT EXISTS crop_observations (
            id TEXT PRIMARY KEY NOT NULL,
            establishment_id TEXT NOT NULL,
            cycle_id TEXT NOT NULL,
            plot_id TEXT NOT NULL,
            observed_at_epoch_ms INTEGER NOT NULL,
            category TEXT NOT NULL,
            title TEXT NOT NULL,
            description TEXT NOT NULL DEFAULT '',
            severity TEXT,
            status TEXT NOT NULL DEFAULT 'OPEN',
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
        "CREATE INDEX IF NOT EXISTS idx_obs_cycle_date ON crop_observations(cycle_id, observed_at_epoch_ms);",
    ),
)

val FARM_MIGRATION_4_TO_5: SchemaMigration = SqlSchemaMigration(
    fromVersion = 4,
    toVersion = 5,
    statements = listOf(
        "ALTER TABLE fertilizer_products ADD COLUMN bag_weight_kg REAL;",
        "ALTER TABLE fertilizer_products ADD COLUMN custom_unit_label TEXT NOT NULL DEFAULT '';",
        "ALTER TABLE fertilizer_products ADD COLUMN photo_uri TEXT;",
    ),
)

val FARM_MIGRATION_5_TO_6: SchemaMigration = SqlSchemaMigration(
    fromVersion = 5,
    toVersion = 6,
    statements = listOf(
        """
        CREATE TABLE IF NOT EXISTS irrigation_sessions (
            id TEXT PRIMARY KEY NOT NULL,
            establishment_id TEXT NOT NULL,
            cycle_id TEXT NOT NULL,
            plot_id TEXT NOT NULL,
            irrigated_at_epoch_ms INTEGER NOT NULL,
            method TEXT NOT NULL,
            custom_method TEXT NOT NULL DEFAULT '',
            water_source TEXT NOT NULL,
            custom_water_source TEXT NOT NULL DEFAULT '',
            duration_value REAL NOT NULL,
            duration_unit TEXT NOT NULL,
            irrigated_area REAL NOT NULL,
            area_unit TEXT NOT NULL,
            expense REAL,
            notes TEXT NOT NULL DEFAULT '',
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
        "CREATE INDEX IF NOT EXISTS idx_irrigation_cycle_date ON irrigation_sessions(cycle_id, irrigated_at_epoch_ms);",
    ),
)

val FARM_MIGRATION_6_TO_7: SchemaMigration = SqlSchemaMigration(
    fromVersion = 6,
    toVersion = 7,
    statements = listOf(
        """
        CREATE TABLE IF NOT EXISTS expense_sessions (
            id TEXT PRIMARY KEY NOT NULL,
            farm_id TEXT NOT NULL,
            establishment_id TEXT,
            cycle_id TEXT,
            plot_id TEXT,
            occurred_at_epoch_ms INTEGER NOT NULL,
            category TEXT NOT NULL,
            custom_category TEXT NOT NULL DEFAULT '',
            amount REAL NOT NULL,
            notes TEXT NOT NULL DEFAULT '',
            photo_uri TEXT,
            created_at_epoch_ms INTEGER NOT NULL,
            updated_at_epoch_ms INTEGER NOT NULL,
            sync_state TEXT NOT NULL DEFAULT 'PENDING_CREATE',
            version INTEGER NOT NULL DEFAULT 1,
            FOREIGN KEY(farm_id) REFERENCES farms(id) ON DELETE RESTRICT,
            FOREIGN KEY(establishment_id) REFERENCES crop_establishments(id) ON DELETE RESTRICT,
            FOREIGN KEY(cycle_id) REFERENCES production_cycles(id) ON DELETE RESTRICT,
            FOREIGN KEY(plot_id) REFERENCES land_plots(id) ON DELETE RESTRICT
        );
        """.trimIndent(),
        "CREATE INDEX IF NOT EXISTS idx_expense_farm_date ON expense_sessions(farm_id, occurred_at_epoch_ms);",
        "CREATE INDEX IF NOT EXISTS idx_expense_cycle_date ON expense_sessions(cycle_id, occurred_at_epoch_ms);",
    ),
)

val DEFAULT_DATABASE_MIGRATIONS: List<SchemaMigration> = listOf(
    FARM_MIGRATION_1_TO_2,
    FARM_MIGRATION_2_TO_3,
    FARM_MIGRATION_3_TO_4,
    FARM_MIGRATION_4_TO_5,
    FARM_MIGRATION_5_TO_6,
    FARM_MIGRATION_6_TO_7,
)
