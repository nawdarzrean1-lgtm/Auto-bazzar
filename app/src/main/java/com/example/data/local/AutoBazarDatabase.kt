package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [CarListingEntity::class, FavoriteEntity::class],
  version = 2,
  exportSchema = false
)
abstract class AutoBazarDatabase : RoomDatabase() {
  abstract fun carDao(): CarDao

  companion object {
    @Volatile private var INSTANCE: AutoBazarDatabase? = null

    fun getInstance(context: Context): AutoBazarDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                AutoBazarDatabase::class.java,
                "autobazar_db"
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}

object SeedMarketplaceData {
  const val SYSTEM_SEED_OWNER = "system_seed"

  fun defaultListings(now: Long = System.currentTimeMillis()): List<CarListingEntity> =
    listOf(
      CarListingEntity(
        id = "seed-ford-explorer-2016",
        make = "Ford",
        model = "Explorer XLT",
        year = 2016,
        priceUsd = 15200,
        mileageKm = 110000,
        city = "Erbil",
        fuelType = "Petrol",
        bodyType = "SUV",
        phone = "0750 441 2890",
        description =
          "Clean US-spec Ford Explorer XLT, 4WD, panoramic roof, neat interior, engine and gearbox in excellent condition.",
        imageUrl =
          "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?auto=format&fit=crop&w=900&q=85",
        sponsored = true,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 10_000L
      ),
      CarListingEntity(
        id = "seed-bmw-m5-2023",
        make = "BMW",
        model = "M5 Competition",
        year = 2023,
        priceUsd = 89500,
        mileageKm = 14500,
        city = "Erbil",
        fuelType = "Petrol",
        bodyType = "Luxury",
        phone = "0750 320 9911",
        description =
          "Zero paint, full carbon fiber package, Bowers & Wilkins audio, ceramic coated and garage kept in Empire World.",
        imageUrl =
          "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=900&q=85",
        sponsored = true,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 20_000L
      ),
      CarListingEntity(
        id = "seed-toyota-camry-2024",
        make = "Toyota",
        model = "Camry XSE",
        year = 2024,
        priceUsd = 28900,
        mileageKm = 8200,
        city = "Sulaymaniyah",
        fuelType = "Hybrid",
        bodyType = "Sedan",
        phone = "0770 112 4488",
        description =
          "Cihan Motors warranty, red leather interior, radar cruise control, blind spot monitor, like brand new.",
        imageUrl =
          "https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 30_000L
      ),
      CarListingEntity(
        id = "seed-toyota-landcruiser-2023",
        make = "Toyota",
        model = "Land Cruiser GXR V6 Twin-Turbo",
        year = 2023,
        priceUsd = 76500,
        mileageKm = 21000,
        city = "Erbil",
        fuelType = "Petrol",
        bodyType = "SUV",
        phone = "0750 812 0044",
        description =
          "GCC spec Cihan Motors, 7-seater, cool box, 360 camera, zero accidents or paint, ready for inspection.",
        imageUrl =
          "https://images.unsplash.com/photo-1594502184342-2e12f877aa73?auto=format&fit=crop&w=900&q=85",
        sponsored = true,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 35_000L
      ),
      CarListingEntity(
        id = "seed-mercedes-e350-2022",
        make = "Mercedes",
        model = "E350 AMG Line",
        year = 2022,
        priceUsd = 46500,
        mileageKm = 29000,
        city = "Duhok",
        fuelType = "Petrol",
        bodyType = "Luxury",
        phone = "0750 778 3322",
        description =
          "Full option AMG styling, 360-degree camera, ambient lighting, Burmester sound, clean title.",
        imageUrl =
          "https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 40_000L
      ),
      CarListingEntity(
        id = "seed-mercedes-g63-2023",
        make = "Mercedes",
        model = "G63 AMG Night Package",
        year = 2023,
        priceUsd = 188000,
        mileageKm = 9500,
        city = "Erbil",
        fuelType = "Petrol",
        bodyType = "Luxury",
        phone = "0750 990 1122",
        description =
          "Matte black factory finish, red stitched Nappa leather, carbon steering wheel, full BrightCastle service record.",
        imageUrl =
          "https://images.unsplash.com/photo-1520031441872-265e4ff70366?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 45_000L
      ),
      CarListingEntity(
        id = "seed-nissan-pathfinder-2024",
        make = "Nissan",
        model = "Pathfinder Platinum",
        year = 2024,
        priceUsd = 41200,
        mileageKm = 11000,
        city = "Baghdad",
        fuelType = "Petrol",
        bodyType = "SUV",
        phone = "0780 654 2210",
        description =
          "7-seater family SUV, head-up display, quilted leather seats, spotless condition inside and out.",
        imageUrl =
          "https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 50_000L
      ),
      CarListingEntity(
        id = "seed-audi-rs7-2022",
        make = "Audi",
        model = "RS7 Sportback",
        year = 2022,
        priceUsd = 78000,
        mileageKm = 19400,
        city = "Erbil",
        fuelType = "Petrol",
        bodyType = "Luxury",
        phone = "0750 901 5544",
        description =
          "Twin-turbo V8, carbon optic package, ceramic brakes, full dealer service history.",
        imageUrl =
          "https://images.unsplash.com/photo-1603584173870-7f23fdae1b7a?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 60_000L
      ),
      CarListingEntity(
        id = "seed-vw-golf-r-2023",
        make = "Volkswagen",
        model = "Golf R 4Motion",
        year = 2023,
        priceUsd = 38700,
        mileageKm = 16800,
        city = "Kirkuk",
        fuelType = "Petrol",
        bodyType = "Sedan",
        phone = "0771 340 8821",
        description =
          "Akrapovic titanium exhaust, DCC adaptive chassis, digital cockpit, zero accidents and full inspection report.",
        imageUrl =
          "https://images.unsplash.com/photo-1541899481282-d53bffe3c35d?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 70_000L
      ),
      CarListingEntity(
        id = "seed-geely-monjaro-2024",
        make = "Geely",
        model = "Monjaro Flagship",
        year = 2024,
        priceUsd = 31400,
        mileageKm = 4500,
        city = "Sulaymaniyah",
        fuelType = "Hybrid",
        bodyType = "SUV",
        phone = "0770 889 1205",
        description =
          "Official Iraq dealer warranty, triple panoramic display, suede headliner, AWD, barely driven.",
        imageUrl =
          "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 80_000L
      ),
      CarListingEntity(
        id = "seed-kia-sportage-2024",
        make = "Kia",
        model = "Sportage GT-Line",
        year = 2024,
        priceUsd = 27800,
        mileageKm = 9400,
        city = "Erbil",
        fuelType = "Petrol",
        bodyType = "SUV",
        phone = "0750 234 7766",
        description =
          "Panoramic sunroof, dual curved 12.3-inch screens, heated & cooled seats, NIM agency warranty.",
        imageUrl =
          "https://images.unsplash.com/photo-1609521263047-f8f205293f24?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 90_000L
      ),
      CarListingEntity(
        id = "seed-hyundai-elantra-2023",
        make = "Hyundai",
        model = "Elantra Limited",
        year = 2023,
        priceUsd = 19600,
        mileageKm = 24000,
        city = "Sulaymaniyah",
        fuelType = "Petrol",
        bodyType = "Sedan",
        phone = "0770 554 9012",
        description =
          "Bose premium audio, leather interior, wireless CarPlay, clean title, very economical daily sedan.",
        imageUrl =
          "https://images.unsplash.com/photo-1552519507-da3b142c6e3d?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 100_000L
      ),
      CarListingEntity(
        id = "seed-lexus-lx600-2023",
        make = "Lexus",
        model = "LX 600 F-Sport",
        year = 2023,
        priceUsd = 112000,
        mileageKm = 13200,
        city = "Duhok",
        fuelType = "Petrol",
        bodyType = "Luxury",
        phone = "0750 612 3300",
        description =
          "Twin-turbo V6, Mark Levinson 25-speaker sound, hydraulic height control, clean GCC specification.",
        imageUrl =
          "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 110_000L
      ),
      CarListingEntity(
        id = "seed-range-rover-2023",
        make = "Land Rover",
        model = "Range Rover Autobiography",
        year = 2023,
        priceUsd = 149000,
        mileageKm = 11500,
        city = "Erbil",
        fuelType = "Hybrid",
        bodyType = "Luxury",
        phone = "0750 400 7788",
        description =
          "Executive rear seating, Meridian Signature sound, pixel LED headlights, zero scratches.",
        imageUrl =
          "https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 120_000L
      ),
      CarListingEntity(
        id = "seed-dodge-charger-2022",
        make = "Dodge",
        model = "Charger R/T Scat Pack",
        year = 2022,
        priceUsd = 34500,
        mileageKm = 32000,
        city = "Baghdad",
        fuelType = "Petrol",
        bodyType = "Sedan",
        phone = "0780 998 4411",
        description =
          "6.4L HEMI V8, Brembo 6-piston brakes, widebody stance, clean inspection and fresh tires.",
        imageUrl =
          "https://images.unsplash.com/photo-1583121274602-3e2820c69888?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 130_000L
      ),
      CarListingEntity(
        id = "seed-chevrolet-tahoe-2023",
        make = "Chevrolet",
        model = "Tahoe Z71 4WD",
        year = 2023,
        priceUsd = 54900,
        mileageKm = 18500,
        city = "Kirkuk",
        fuelType = "Petrol",
        bodyType = "SUV",
        phone = "0771 702 1980",
        description =
          "5.3L V8, magnetic ride control, panoramic sunroof, captain chairs, GCC warranty.",
        imageUrl =
          "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 140_000L
      ),
      CarListingEntity(
        id = "seed-ford-f150-raptor-2023",
        make = "Ford",
        model = "F-150 Raptor",
        year = 2023,
        priceUsd = 73500,
        mileageKm = 16000,
        city = "Erbil",
        fuelType = "Petrol",
        bodyType = "Pickup",
        phone = "0750 519 8877",
        description =
          "Fox Live Valve shocks, 37-inch performance package, Recaro seats, B&O unleashed audio.",
        imageUrl =
          "https://images.unsplash.com/photo-1551830820-330a71b99659?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 150_000L
      ),
      CarListingEntity(
        id = "seed-bmw-x6-2022",
        make = "BMW",
        model = "X6 M50i",
        year = 2022,
        priceUsd = 68900,
        mileageKm = 27500,
        city = "Sulaymaniyah",
        fuelType = "Petrol",
        bodyType = "SUV",
        phone = "0770 301 6677",
        description =
          "Illuminated kidney grille, laser headlights, Harman Kardon surround sound, spotless condition.",
        imageUrl =
          "https://images.unsplash.com/photo-1556189250-72ba954cfc2b?auto=format&fit=crop&w=900&q=85",
        sponsored = false,
        ownerId = SYSTEM_SEED_OWNER,
        createdAt = now - 160_000L
      )
    )
}
