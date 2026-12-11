package com.gokturk.donutlobby;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class GokturkDonutLobbyPlugin extends JavaPlugin {

    private static final int OUTER_RADIUS = 16;
    private static final int INNER_RADIUS = 6;
    private static final Map<Character, String[]> GLYPHS = new HashMap<>();

    static {
        GLYPHS.put('G', new String[]{
                " ### ",
                "#   #",
                "#    ",
                "# ###",
                "#   #",
                "#   #",
                " ### "
        });
        GLYPHS.put('O', new String[]{
                " ### ",
                "#   #",
                "#   #",
                "#   #",
                "#   #",
                "#   #",
                " ### "
        });
        GLYPHS.put('K', new String[]{
                "#   #",
                "#  # ",
                "# #  ",
                "##   ",
                "# #  ",
                "#  # ",
                "#   #"
        });
        GLYPHS.put('T', new String[]{
                "#####",
                "  #  ",
                "  #  ",
                "  #  ",
                "  #  ",
                "  #  ",
                "  #  "
        });
        GLYPHS.put('U', new String[]{
                "#   #",
                "#   #",
                "#   #",
                "#   #",
                "#   #",
                "#   #",
                " ### "
        });
        GLYPHS.put('R', new String[]{
                "#### ",
                "#   #",
                "#   #",
                "#### ",
                "# #  ",
                "#  # ",
                "#   #"
        });
        GLYPHS.put('S', new String[]{
                " ####",
                "#    ",
                "#    ",
                " ### ",
                "    #",
                "    #",
                "#### "
        });
        GLYPHS.put('M', new String[]{
                "#   #",
                "## ##",
                "# # #",
                "#   #",
                "#   #",
                "#   #",
                "#   #"
        });
        GLYPHS.put('P', new String[]{
                "#### ",
                "#   #",
                "#   #",
                "#### ",
                "#    ",
                "#    ",
                "#    "
        });
    }

    @Override
    public void onEnable() {
        getLogger().info("GokturkDonutLobbyPlugin aktif edildi.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cBu komut sadece oyuncular tarafından kullanılabilir.");
            return true;
        }

        if (!player.isOp() && !player.hasPermission("gokturk.donutlobby.use")) {
            player.sendMessage("§cBu komutu kullanma yetkin yok.");
            return true;
        }

        String cmd = command.getName().toLowerCase(Locale.ROOT);
        Vector forward = getHorizontalForward(player);

        switch (cmd) {
            case "donutlobby" -> {
                Location center = player.getLocation().clone().add(forward.clone().multiply(OUTER_RADIUS + 4));
                buildDonutLobby(center);
                player.sendMessage("§6[Göktürk] §aDetaylı Donut SMP Lobby oluşturuldu.");
                return true;
            }
            case "gokturkyaz" -> {
                Location signAnchor = player.getLocation().clone().add(forward.clone().multiply(8));
                buildGokturkSign(signAnchor, forward);
                player.sendMessage("§6[Göktürk] §aÖnünüzde bloklarla §eGOKTURKSMP §ayazısı örüldü.");
                return true;
            }
            case "gokturklobby" -> {
                Location lobbyCenter = player.getLocation().clone().add(forward.clone().multiply(OUTER_RADIUS + 4));
                buildDonutLobby(lobbyCenter);

                // Spawn/giriş noktasının hemen önünde görünecek şekilde konumlandır
                Location frontAnchor = lobbyCenter.clone().add(forward.clone().multiply(-(OUTER_RADIUS - 3)));
                buildGokturkSign(frontAnchor, forward);

                player.sendMessage("§6[Göktürk] §aDonut SMP Lobby ve önündeki §eGOKTURKSMP §ayazısı hazır.");
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private Vector getHorizontalForward(Player player) {
        Vector dir = player.getLocation().getDirection().setY(0);
        if (dir.lengthSquared() < 0.0001) {
            return new Vector(0, 0, 1);
        }
        return dir.normalize();
    }

    private void buildDonutLobby(Location center) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }

        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();

        double outerSq = OUTER_RADIUS * OUTER_RADIUS;
        double innerSq = INNER_RADIUS * INNER_RADIUS;

        for (int dx = -OUTER_RADIUS - 2; dx <= OUTER_RADIUS + 2; dx++) {
            for (int dz = -OUTER_RADIUS - 2; dz <= OUTER_RADIUS + 2; dz++) {
                double distSq = dx * dx + dz * dz;

                // Üst alanı temizle
                for (int dy = 1; dy <= 11; dy++) {
                    setType(world, cx + dx, cy + dy, cz + dz, Material.AIR);
                }

                // Alt destek katmanı
                if (distSq <= outerSq + 2) {
                    setType(world, cx + dx, cy - 2, cz + dz, Material.DEEPSLATE);
                }

                if (distSq <= outerSq && distSq >= innerSq) {
                    boolean isOuterRim = distSq >= (OUTER_RADIUS - 1.4) * (OUTER_RADIUS - 1.4);
                    boolean isInnerRim = distSq <= (INNER_RADIUS + 1.4) * (INNER_RADIUS + 1.4);

                    Material floor;
                    if (isOuterRim) {
                        floor = ((Math.abs(dx + dz) % 2) == 0)
                                ? Material.CHISELED_DEEPSLATE
                                : Material.DARK_OAK_PLANKS;
                    } else if (isInnerRim) {
                        floor = Material.POLISHED_BLACKSTONE;
                    } else {
                        int checker = Math.floorMod(dx + dz, 4);
                        floor = switch (checker) {
                            case 0 -> Material.DEEPSLATE_TILES;
                            case 1 -> Material.SMOOTH_STONE;
                            case 2 -> Material.POLISHED_ANDESITE;
                            default -> Material.DEEPSLATE_BRICKS;
                        };
                    }
                    setType(world, cx + dx, cy, cz + dz, floor);

                    // Dış halka korkuluk, sütun ve fener detayları
                    if (isOuterRim) {
                        boolean cardinalOrCorner = (Math.abs(dx) == OUTER_RADIUS && Math.abs(dz) % 4 == 0)
                                || (Math.abs(dz) == OUTER_RADIUS && Math.abs(dx) % 4 == 0);
                        if (cardinalOrCorner) {
                            setType(world, cx + dx, cy + 1, cz + dz, Material.DARK_OAK_FENCE);
                            setType(world, cx + dx, cy + 2, cz + dz, Material.DARK_OAK_FENCE);
                            setType(world, cx + dx, cy + 3, cz + dz, Material.LANTERN);
                        } else if (Math.abs(dx) == OUTER_RADIUS || Math.abs(dz) == OUTER_RADIUS || distSq >= (OUTER_RADIUS - 0.8) * (OUTER_RADIUS - 0.8)) {
                            if ((Math.abs(dx) + Math.abs(dz)) % 2 == 0) {
                                setType(world, cx + dx, cy + 1, cz + dz, Material.DARK_OAK_FENCE);
                            } else if ((Math.abs(dx) * Math.abs(dz)) % 5 == 0) {
                                setType(world, cx + dx, cy + 1, cz + dz, Material.AZALEA_LEAVES);
                            }
                        }
                    }

                    // İç çember aydınlatma noktaları
                    if (isInnerRim && (Math.abs(dx) + Math.abs(dz)) % 4 == 0) {
                        setType(world, cx + dx, cy + 1, cz + dz, Material.SOUL_LANTERN);
                    }
                } else if (distSq < innerSq) {
                    // Donut ortasındaki çökük merkez havuzu / halkası
                    setType(world, cx + dx, cy - 1, cz + dz, Material.DARK_PRISMARINE);
                    if (distSq <= 2.25) {
                        setType(world, cx + dx, cy - 1, cz + dz, Material.SEA_LANTERN);
                        setType(world, cx + dx, cy, cz + dz, Material.TINTED_GLASS);
                    } else if (distSq <= 6.25 && (Math.abs(dx) + Math.abs(dz)) % 2 == 0) {
                        setType(world, cx + dx, cy, cz + dz, Material.GLOWSTONE);
                    }
                }
            }
        }
    }

    private void buildGokturkSign(Location anchor, Vector forward) {
        World world = anchor.getWorld();
        if (world == null) {
            return;
        }

        String text = "GOKTURKSMP";
        int glyphWidth = 5;
        int glyphHeight = 7;
        int spacing = 1;
        int totalWidth = text.length() * (glyphWidth + spacing) - spacing;

        // Sağ vektörü (yazı yatayda soldan sağa dizilir)
        Vector right = new Vector(-forward.getZ(), 0, forward.getX()).normalize();

        int baseX = anchor.getBlockX();
        int baseY = anchor.getBlockY() + 2;
        int baseZ = anchor.getBlockZ();

        int halfWidth = totalWidth / 2;

        // Yazının arkasındaki koyu taş panel ve altın bordür
        for (int w = -halfWidth - 3; w <= halfWidth + 2; w++) {
            for (int h = -2; h <= glyphHeight + 2; h++) {
                int bx = baseX + (int) Math.round(right.getX() * w + forward.getX() * 2);
                int by = baseY + h;
                int bz = baseZ + (int) Math.round(right.getZ() * w + forward.getZ() * 2);
                setType(world, bx, by, bz, Material.DEEPSLATE_BRICKS);

                if (h == -2 || h == glyphHeight + 2) {
                    int trimX = baseX + (int) Math.round(right.getX() * w + forward.getX() * 1);
                    int trimZ = baseZ + (int) Math.round(right.getZ() * w + forward.getZ() * 1);
                    setType(world, trimX, by, trimZ, Material.GOLD_BLOCK);
                }
            }
        }

        // G-O-K-T-U-R-K-S-M-P harflerini bloklarla örme
        int cursorOffset = -halfWidth;
        for (int i = 0; i < text.length(); i++) {
            char ch = Character.toUpperCase(text.charAt(i));
            String[] pattern = GLYPHS.get(ch);
            if (pattern != null) {
                for (int row = 0; row < glyphHeight; row++) {
                    String line = pattern[row];
                    int yPos = baseY + (glyphHeight - 1 - row);
                    for (int col = 0; col < glyphWidth; col++) {
                        if (line.charAt(col) == '#') {
                            int horiz = cursorOffset + col;
                            int frontX = baseX + (int) Math.round(right.getX() * horiz);
                            int frontZ = baseZ + (int) Math.round(right.getZ() * horiz);

                            int backX = baseX + (int) Math.round(right.getX() * horiz + forward.getX() * 1);
                            int backZ = baseZ + (int) Math.round(right.getZ() * horiz + forward.getZ() * 1);

                            Material frontMat = (i >= 7) ? Material.GOLD_BLOCK : Material.YELLOW_CONCRETE;
                            Material depthMat = Material.ORANGE_CONCRETE;

                            setType(world, frontX, yPos, frontZ, frontMat);
                            setType(world, backX, yPos, backZ, depthMat);
                        }
                    }
                }
            }
            cursorOffset += glyphWidth + spacing;
        }
    }

    private void setType(World world, int x, int y, int z, Material material) {
        Block block = world.getBlockAt(x, y, z);
        if (block.getType() != material) {
            block.setType(material, false);
        }
    }
        }
                      
