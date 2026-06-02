# Migrates Java sources to wildlife.* package layout under src/wildlife/
$root = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
if (-not (Test-Path "$root\src\Entity")) { $root = Split-Path $PSScriptRoot -Parent }
$srcRoot = Join-Path $root "src"

$pathMap = @{
    "Main.java" = "wildlife/Main.java"
    "Entity\Entity.java" = "wildlife/entity/Entity.java"
    "Entity\Animal\Animal.java" = "wildlife/entity/animal/Animal.java"
    "Entity\Animal\Herbivore\Herbivore.java" = "wildlife/entity/animal/herbivore/Herbivore.java"
    "Entity\Animal\Herbivore\Rabbit.java" = "wildlife/entity/animal/herbivore/Rabbit.java"
    "Entity\Animal\Herbivore\Elephant.java" = "wildlife/entity/animal/herbivore/Elephant.java"
    "Entity\Animal\Herbivore\Fish.java" = "wildlife/entity/animal/Fish.java"
    "Entity\Animal\Carnivore\Carnivore.java" = "wildlife/entity/animal/carnivore/Carnivore.java"
    "Entity\Animal\Carnivore\Wolf.java" = "wildlife/entity/animal/carnivore/Wolf.java"
    "Entity\Plant\Plant.java" = "wildlife/entity/plant/Plant.java"
    "Entity\Plant\Grass.java" = "wildlife/entity/plant/Grass.java"
    "Entity\Plant\Alga.java" = "wildlife/entity/plant/Alga.java"
    "Entity\Plant\Tree.java" = "wildlife/entity/plant/Tree.java"
    "Entity\Plant\SeedlingTree.java" = "wildlife/entity/plant/SeedlingTree.java"
    "Entity\Plant\YoungTree.java" = "wildlife/entity/plant/YoungTree.java"
    "Entity\Plant\MatureTree.java" = "wildlife/entity/plant/MatureTree.java"
    "Entity\Plant\Apple.java" = "wildlife/entity/plant/Apple.java"
    "Entity\Obtacle\Stone.java" = "wildlife/entity/obstacle/Stone.java"
    "Environment\Environment.java" = "wildlife/environment/Environment.java"
    "Environment\Map.java" = "wildlife/environment/Map.java"
    "Environment\GameClock.java" = "wildlife/environment/GameClock.java"
    "SimulationEngine\SimulationEngine.java" = "wildlife/simulation/SimulationEngine.java"
    "Event\EventManager.java" = "wildlife/event/EventManager.java"
    "Event\GameEvent.java" = "wildlife/event/GameEvent.java"
    "Event\EventType.java" = "wildlife/event/EventType.java"
    "SurvivalStrategy\SurvivalStrategy.java" = "wildlife/strategy/SurvivalStrategy.java"
    "SurvivalStrategy\PassiveStrategy.java" = "wildlife/strategy/PassiveStrategy.java"
    "SurvivalStrategy\AggressiveStrategy.java" = "wildlife/strategy/AggressiveStrategy.java"
    "SurvivalStrategy\FindFoodStrategy.java" = "wildlife/strategy/FindFoodStrategy.java"
    "SurvivalStrategy\FindWaterStrategy.java" = "wildlife/strategy/FindWaterStrategy.java"
    "SurvivalStrategy\HunterStrategy.java" = "wildlife/strategy/HunterStrategy.java"
    "SurvivalStrategy\ScaredStrategy.java" = "wildlife/strategy/ScaredStrategy.java"
    "Vector2D\Vector2D.java" = "wildlife/util/Vector2D.java"
    "UIandRender\Card\IRenderer.java" = "wildlife/ui/card/IRenderer.java"
    "UIandRender\Card\BasicRenderer.java" = "wildlife/ui/card/BasicRenderer.java"
    "UIandRender\Card\GraphicRenderer.java" = "wildlife/ui/card/GraphicRenderer.java"
    "UIandRender\Card\Menu.java" = "wildlife/ui/card/Menu.java"
    "UIandRender\Card\Setup.java" = "wildlife/ui/card/Setup.java"
    "UIandRender\Card\EntityVisualRenderer.java" = "wildlife/ui/card/EntityVisualRenderer.java"
    "UIandRender\Card\AbstractSpriteSheetRenderer.java" = "wildlife/ui/card/AbstractSpriteSheetRenderer.java"
    "UIandRender\Card\AnimalSpriteRenderer.java" = "wildlife/ui/card/AnimalSpriteRenderer.java"
    "UIandRender\Card\PlantSpriteRenderer.java" = "wildlife/ui/card/PlantSpriteRenderer.java"
    "UIandRender\Card\AppleRenderer.java" = "wildlife/ui/card/AppleRenderer.java"
    "UIandRender\Card\AnimalAnimationState.java" = "wildlife/ui/card/AnimalAnimationState.java"
    "UIandRender\Tool\ZoomCamera.java" = "wildlife/ui/tool/ZoomCamera.java"
    "UIandRender\Tool\StatPanel.java" = "wildlife/ui/tool/StatPanel.java"
    "UIandRender\Tool\EntityPopup.java" = "wildlife/ui/tool/EntityPopup.java"
    "UIandRender\Tool\SpawnToolbar.java" = "wildlife/ui/tool/SpawnToolbar.java"
    "UIandRenderer\Event\DashboardModel.java" = "wildlife/ui/dashboard/DashboardModel.java"
    "UIandRenderer\Event\DashboardPanel.java" = "wildlife/ui/dashboard/DashboardPanel.java"
    "UIandRenderer\Event\DashboardController.java" = "wildlife/ui/dashboard/DashboardController.java"
    "UIandRenderer\Sounds\SoundManager.java" = "wildlife/ui/sound/SoundManager.java"
}

function Transform-Source([string]$content) {
    if ($content -notmatch '^\s*package\s') {
        $content = "package wildlife;`n`n" + $content
    }
    $content = $content -replace 'package UIandRenderer\.Sounds;', 'package wildlife.ui.sound;'
    $content = $content -replace 'package UIandRenderer\.Event;', 'package wildlife.ui.dashboard;'
    $content = $content -replace 'package UIandRender\.Tool;', 'package wildlife.ui.tool;'
    $content = $content -replace 'package UIandRender\.Card;', 'package wildlife.ui.card;'
    $content = $content -replace 'package SurvivalStrategy;', 'package wildlife.strategy;'
    $content = $content -replace 'package SimulationEngine;', 'package wildlife.simulation;'
    $content = $content -replace 'package Vector2D;', 'package wildlife.util;'
    $content = $content -replace 'package Environment;', 'package wildlife.environment;'
    $content = $content -replace 'package Entity\.Obtacle;', 'package wildlife.entity.obstacle;'
    $content = $content -replace 'package Entity\.Plant;', 'package wildlife.entity.plant;'
    $content = $content -replace 'package Entity\.Animal\.Carnivore;', 'package wildlife.entity.animal.carnivore;'
    $content = $content -replace 'package Entity\.Animal\.Herbivore;', 'package wildlife.entity.animal.herbivore;'
    $content = $content -replace 'package Entity\.Animal;', 'package wildlife.entity.animal;'
    $content = $content -replace 'package Entity;', 'package wildlife.entity;'
    $content = $content -replace 'package Event;', 'package wildlife.event;'

    $content = $content -replace 'import UIandRenderer\.Sounds\.', 'import wildlife.ui.sound.'
    $content = $content -replace 'import UIandRenderer\.Event\.', 'import wildlife.ui.dashboard.'
    $content = $content -replace 'import UIandRender\.Tool\.', 'import wildlife.ui.tool.'
    $content = $content -replace 'import UIandRender\.Card\.', 'import wildlife.ui.card.'
    $content = $content -replace 'import SurvivalStrategy\.', 'import wildlife.strategy.'
    $content = $content -replace 'import SimulationEngine\.', 'import wildlife.simulation.'
    $content = $content -replace 'import Vector2D\.', 'import wildlife.util.'
    $content = $content -replace 'import Environment\.', 'import wildlife.environment.'
    $content = $content -replace 'import Entity\.Obtacle\.', 'import wildlife.entity.obstacle.'
    $content = $content -replace 'import Entity\.Plant\.', 'import wildlife.entity.plant.'
    $content = $content -replace 'import Entity\.Animal\.Carnivore\.', 'import wildlife.entity.animal.carnivore.'
    $content = $content -replace 'import Entity\.Animal\.Herbivore\.', 'import wildlife.entity.animal.herbivore.'
    $content = $content -replace 'import Entity\.Animal\.', 'import wildlife.entity.animal.'
    $content = $content -replace 'import Entity\.', 'import wildlife.entity.'
    $content = $content -replace 'import Event\.', 'import wildlife.event.'
    return $content
}

foreach ($rel in $pathMap.Keys) {
    $oldPath = Join-Path $srcRoot ($rel -replace '\\', [IO.Path]::DirectorySeparatorChar)
    if (-not (Test-Path $oldPath)) { Write-Warning "Skip missing: $oldPath"; continue }
    $newRel = $pathMap[$rel]
    $newPath = Join-Path $srcRoot ($newRel -replace '/', [IO.Path]::DirectorySeparatorChar)
    $dir = Split-Path $newPath -Parent
    New-Item -ItemType Directory -Force -Path $dir | Out-Null
    $text = Get-Content $oldPath -Raw -Encoding UTF8
    $text = Transform-Source $text
    Set-Content -Path $newPath -Value $text -Encoding UTF8 -NoNewline
}

# Remove old Java trees (keep resources: images, sounds, fonts, map, icons)
$oldDirs = @("Entity", "Environment", "SimulationEngine", "Event", "SurvivalStrategy", "Vector2D", "UIandRender", "UIandRenderer")
foreach ($d in $oldDirs) {
    $p = Join-Path $srcRoot $d
    if (Test-Path $p) { Remove-Item -Recurse -Force $p }
}
$mainOld = Join-Path $srcRoot "Main.java"
if (Test-Path $mainOld) { Remove-Item -Force $mainOld }

Write-Host "Migration complete. New entry: wildlife.Main"
