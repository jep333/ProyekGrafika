@echo off
echo ============================================
echo  Platypus Space Shooter - Build Script
echo ============================================

:: Buat folder output
if not exist "out" mkdir out
if not exist "out\algorithms" mkdir out\algorithms

echo Compiling algorithms...
javac -d out src\algorithms\BresenhamLine.java src\algorithms\BezierCurve.java src\algorithms\FloodFill.java
if %errorlevel% neq 0 ( echo [ERROR] Compile algorithms gagal & pause & exit /b 1 )

echo Compiling game classes...
javac -cp out -d out src\GameState.java src\SoundManager.java src\SpriteLoader.java src\SpriteGenerator.java src\Background.java src\EnemyBullet.java src\Bullet.java src\Explosion.java src\PowerUp.java src\Enemy.java src\Player.java src\GamePanel.java src\Main.java
if %errorlevel% neq 0 ( echo [ERROR] Compile game gagal & pause & exit /b 1 )

echo.
echo [OK] Compile berhasil! Menjalankan game...
echo.
java -cp out Main

pause
