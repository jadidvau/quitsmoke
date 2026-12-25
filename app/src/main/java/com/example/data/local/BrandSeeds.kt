package com.example.data.local

import com.example.data.model.BrandTier
import com.example.data.model.CigaretteBrand

object BrandSeeds {
    val defaultBangladeshBrands: List<CigaretteBrand> = listOf(
        // Ultra-High / Premium Tier (৳21/stick default)
        CigaretteBrand(
            name = "Benson & Hedges",
            variant = "Blue Gold",
            tier = BrandTier.ULTRA_HIGH.name,
            pricePerStickBdt = 21.0,
            sticksPerPack = 20,
            isDefault = false
        ),
        CigaretteBrand(
            name = "Benson & Hedges",
            variant = "Special Filter",
            tier = BrandTier.ULTRA_HIGH.name,
            pricePerStickBdt = 21.0,
            sticksPerPack = 20,
            isDefault = false
        ),
        CigaretteBrand(
            name = "Benson & Hedges",
            variant = "Switch",
            tier = BrandTier.ULTRA_HIGH.name,
            pricePerStickBdt = 21.0,
            sticksPerPack = 20,
            isDefault = false
        ),
        CigaretteBrand(
            name = "Benson & Hedges",
            variant = "Platinum",
            tier = BrandTier.ULTRA_HIGH.name,
            pricePerStickBdt = 21.0,
            sticksPerPack = 20,
            isDefault = false
        ),

        // High Tier (৳16/stick default)
        CigaretteBrand(
            name = "Gold Leaf",
            variant = "John Player Gold Leaf",
            tier = BrandTier.HIGH.name,
            pricePerStickBdt = 16.0,
            sticksPerPack = 20,
            isDefault = true
        ),
        CigaretteBrand(
            name = "Marlboro",
            variant = "Red",
            tier = BrandTier.HIGH.name,
            pricePerStickBdt = 16.0,
            sticksPerPack = 20
        ),
        CigaretteBrand(
            name = "Marlboro",
            variant = "Gold",
            tier = BrandTier.HIGH.name,
            pricePerStickBdt = 16.0,
            sticksPerPack = 20
        ),
        CigaretteBrand(
            name = "Marlboro",
            variant = "Advance",
            tier = BrandTier.HIGH.name,
            pricePerStickBdt = 16.0,
            sticksPerPack = 20
        ),

        // Medium Tier (৳10–৳12/stick default)
        CigaretteBrand(
            name = "John Player",
            variant = "Classic",
            tier = BrandTier.MEDIUM.name,
            pricePerStickBdt = 12.0,
            sticksPerPack = 20
        ),
        CigaretteBrand(
            name = "Lucky Strike",
            variant = "Original",
            tier = BrandTier.MEDIUM.name,
            pricePerStickBdt = 12.0,
            sticksPerPack = 20
        ),
        CigaretteBrand(
            name = "Star",
            variant = "Filter",
            tier = BrandTier.MEDIUM.name,
            pricePerStickBdt = 10.0,
            sticksPerPack = 20
        ),

        // Low Tier (৳7–৳8/stick default)
        CigaretteBrand(
            name = "Derby",
            variant = "Standard",
            tier = BrandTier.LOW.name,
            pricePerStickBdt = 8.0,
            sticksPerPack = 20
        ),
        CigaretteBrand(
            name = "Pilot",
            variant = "Standard",
            tier = BrandTier.LOW.name,
            pricePerStickBdt = 8.0,
            sticksPerPack = 20
        ),
        CigaretteBrand(
            name = "Hollywood",
            variant = "Standard",
            tier = BrandTier.LOW.name,
            pricePerStickBdt = 7.5,
            sticksPerPack = 20
        ),
        CigaretteBrand(
            name = "Navy",
            variant = "Standard",
            tier = BrandTier.LOW.name,
            pricePerStickBdt = 7.5,
            sticksPerPack = 20
        ),
        CigaretteBrand(
            name = "Royals",
            variant = "Classic",
            tier = BrandTier.LOW.name,
            pricePerStickBdt = 7.0,
            sticksPerPack = 20
        ),
        CigaretteBrand(
            name = "Sheikh",
            variant = "Standard",
            tier = BrandTier.LOW.name,
            pricePerStickBdt = 7.0,
            sticksPerPack = 20
        )
    )
}
