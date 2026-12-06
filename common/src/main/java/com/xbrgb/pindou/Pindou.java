/*
 * Copyright [2026] [XiaoB212 of copyright owner]
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */




package com.xbrgb.pindou;

import com.google.gson.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.slf4j.*;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Pindou {
    public static final String MOD_ID = "pindou";
    public static final Logger LOGGER = LoggerFactory.getLogger("Pindou");

    // 显示名 -> 英文 ID（用于方块注册名）
    static final Map<String, String> BRAND_ID_MAP = Map.of(
            "MARD",   "mard",
            "卡卡",   "kakajia",
            "Coco",   "coco",
            "咪小窝", "mixiaowo",
            "DMC",    "dmc",
            "漫漫",   "manmanjia",
            "盼盼",   "panpanpindou"
    );

    // 按顺序加载（物品组顺序）
    static final String[] BRAND_FILES = {
            "MARD.json", "卡卡.json", "Coco.json",
            "咪小窝.json", "DMC.json", "漫漫.json", "盼盼.json"
    };

    private static final Map<String, BrandData> BRANDS = new LinkedHashMap<>();
    private static boolean initialized = false;

    /** MapColor 常量 + 它的调色板 RGB（写死，避免依赖映射的字段名）。 */
    private record Palette(MapColor color, int rgb) {}

    /**
     * 地图调色板。拼豆颜色只能就近映射到这些固定色，
     * 想要更细就往表里加 MapColor 常量（记得配对 RGB）。
     */
    private static final Palette[] MAP_PALETTE = {
            new Palette(MapColor.GRASS, 0x7FB238),
            new Palette(MapColor.SAND, 0xF7E9A3),
            new Palette(MapColor.WOOL, 0xC7C7C7),
            new Palette(MapColor.FIRE, 0xFF0000),
            new Palette(MapColor.ICE, 0xA0A0FF),
            new Palette(MapColor.METAL, 0xA7A7A7),
            new Palette(MapColor.PLANT, 0x007C00),
            new Palette(MapColor.SNOW, 0xFFFFFF),
            new Palette(MapColor.CLAY, 0xA4A8B8),
            new Palette(MapColor.DIRT, 0x976D4D),
            new Palette(MapColor.STONE, 0x707070),
            new Palette(MapColor.WATER, 0x4040FF),
            new Palette(MapColor.WOOD, 0x8F7748),
            new Palette(MapColor.QUARTZ, 0xFFFCF5),
            new Palette(MapColor.GOLD, 0xFAEE4D),
            new Palette(MapColor.DIAMOND, 0x5CDBD5),
            new Palette(MapColor.LAPIS, 0x4A80FF),
            new Palette(MapColor.EMERALD, 0x00D93A),
            new Palette(MapColor.PODZOL, 0x815631),
            new Palette(MapColor.NETHER, 0x700200),
            new Palette(MapColor.COLOR_ORANGE, 0xD87F33),
            new Palette(MapColor.COLOR_MAGENTA, 0xB24CD8),
            new Palette(MapColor.COLOR_LIGHT_BLUE, 0x6699D8),
            new Palette(MapColor.COLOR_YELLOW, 0xE5E533),
            new Palette(MapColor.COLOR_LIGHT_GREEN, 0x7FCC19),
            new Palette(MapColor.COLOR_PINK, 0xF27FA5),
            new Palette(MapColor.COLOR_GRAY, 0x4C4C4C),
            new Palette(MapColor.COLOR_LIGHT_GRAY, 0x999999),
            new Palette(MapColor.COLOR_CYAN, 0x4C7F99),
            new Palette(MapColor.COLOR_PURPLE, 0x7F3FB2),
            new Palette(MapColor.COLOR_BLUE, 0x334CB2),
            new Palette(MapColor.COLOR_BROWN, 0x664C33),
            new Palette(MapColor.COLOR_GREEN, 0x667F33),
            new Palette(MapColor.COLOR_RED, 0x993333),
            new Palette(MapColor.COLOR_BLACK, 0x191919),
            new Palette(MapColor.TERRACOTTA_WHITE, 0xD1B1A1),
            new Palette(MapColor.TERRACOTTA_ORANGE, 0x9F5224),
            new Palette(MapColor.TERRACOTTA_MAGENTA, 0x95576C),
            new Palette(MapColor.TERRACOTTA_LIGHT_BLUE, 0x706C8A),
            new Palette(MapColor.TERRACOTTA_YELLOW, 0xBA8524),
            new Palette(MapColor.TERRACOTTA_LIGHT_GREEN, 0x677535),
            new Palette(MapColor.TERRACOTTA_PINK, 0xA04D4E),
            new Palette(MapColor.TERRACOTTA_GRAY, 0x392923),
            new Palette(MapColor.TERRACOTTA_LIGHT_GRAY, 0x876B62),
            new Palette(MapColor.TERRACOTTA_CYAN, 0x575C5C),
            new Palette(MapColor.TERRACOTTA_PURPLE, 0x7A4958),
            new Palette(MapColor.TERRACOTTA_BLUE, 0x4C3E5C),
            new Palette(MapColor.TERRACOTTA_BROWN, 0x4C3223),
            new Palette(MapColor.TERRACOTTA_GREEN, 0x4C522A),
            new Palette(MapColor.TERRACOTTA_RED, 0x8E3C2E),
            new Palette(MapColor.TERRACOTTA_BLACK, 0x251610),
            new Palette(MapColor.CRIMSON_NYLIUM, 0xBD3031),
            new Palette(MapColor.CRIMSON_STEM, 0x943F61),
            new Palette(MapColor.CRIMSON_HYPHAE, 0x5C191D),
            new Palette(MapColor.WARPED_NYLIUM, 0x167E86),
            new Palette(MapColor.WARPED_STEM, 0x3A8E8C),
            new Palette(MapColor.WARPED_HYPHAE, 0x562C3E),
            new Palette(MapColor.WARPED_WART_BLOCK, 0x14B485),
            new Palette(MapColor.DEEPSLATE, 0x646464),
            new Palette(MapColor.RAW_IRON, 0xD8AF93),
            new Palette(MapColor.GLOW_LICHEN, 0x7FA796)
    };

    /** RGB -> 最近的 MapColor（地图上就靠这个颜色）。 */
    private static MapColor nearestMapColor(int[] rgb) {
        int r = rgb[0], g = rgb[1], b = rgb[2];
        MapColor best = MapColor.STONE;
        long bestDist = Long.MAX_VALUE;
        for (Palette p : MAP_PALETTE) {
            int hex = p.rgb();
            int cr = (hex >> 16) & 0xFF;
            int cg = (hex >> 8) & 0xFF;
            int cb = hex & 0xFF;
            long d = (long) (r - cr) * (r - cr) + (long) (g - cg) * (g - cg) + (long) (b - cb) * (b - cb);
            if (d < bestDist) {
                bestDist = d;
                best = p.color();
            }
        }
        return best;
    }

    public static void init() {
        if (initialized) return;
        initialized = true;
        loadColors();
        registerBlocks();
    }

    private static void loadColors() {
        for (String fileName : BRAND_FILES) {
            String brand = fileName.replace(".json", "");
            try (InputStreamReader reader = new InputStreamReader(
                    Pindou.class.getResourceAsStream("/data/pindou/colors/" + fileName),
                    StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                Map<String, ColorInfo> colors = new LinkedHashMap<>();
                for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                    String code = entry.getKey();
                    JsonObject obj = entry.getValue().getAsJsonObject();
                    String rgbStr = obj.get("color").getAsString();       // "rgb(r,g,b)"
                    int[] rgb = parseRGB(rgbStr);
                    String hex = obj.get("HEX").getAsString();           // "#XXXXXX"
                    colors.put(code, new ColorInfo(rgb, rgbStr, hex));
                }
                BRANDS.put(brand, new BrandData(brand, colors));
                LOGGER.info("Loaded {} colors for brand {}", colors.size(), brand);
            } catch (Exception e) {
                LOGGER.error("Failed to load brand {}", brand, e);
            }
        }
    }

    private static int[] parseRGB(String rgb) {
        String[] parts = rgb.substring(4, rgb.length() - 1).split(",");
        return new int[] {
                Integer.parseInt(parts[0].trim()),
                Integer.parseInt(parts[1].trim()),
                Integer.parseInt(parts[2].trim())
        };
    }

    private static void registerBlocks() {
        for (BrandData brand : BRANDS.values()) {
            String brandId = BRAND_ID_MAP.getOrDefault(brand.brand, brand.brand.toLowerCase());
            for (Map.Entry<String, ColorInfo> entry : brand.colors.entrySet()) {
                String code = entry.getKey();
                ColorInfo info = entry.getValue();
                String blockName = brandId + "_" + code.toLowerCase();
                Block block = new Block(BlockBehaviour.Properties.of()
                        .noOcclusion()
                        .mapColor(nearestMapColor(info.rgb)));   // ← 地图颜色（本次改动）
                // 将 rgbStr 和 hex 传给 PindouBlocks
                PindouBlocks.register(blockName, block, brand.brand, code, info.rgb, info.rgbStr, info.hex);
            }
        }
        PindouCreativeTabs.init(BRANDS);
    }

    public static Map<String, BrandData> getBrands() { return BRANDS; }
    public static String getBrandId(String brand) { return BRAND_ID_MAP.getOrDefault(brand, brand.toLowerCase()); }

    public record ColorInfo(int[] rgb, String rgbStr, String hex) {}
    public record BrandData(String brand, Map<String, ColorInfo> colors) {}
}
