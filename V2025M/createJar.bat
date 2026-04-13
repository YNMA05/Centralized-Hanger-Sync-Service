echo "delete all previous BTrek related file"
del jarFile\BTrek.jar
rmdir /s /Q jarFile\properties
rmdir /s /Q jarFile\images
rmdir /s /Q jarFile\setup
rmdir /s /Q jarFile\help
rmdir /s /Q jarFile\printResrc
rmdir /s /Q jarFile\lib
rmdir /s /Q jarFile\rockey
rmdir /s /Q jarFile\designSeq

echo "creating the excutable jar file for the smart mrt btrek software"
cd build\classes
jar -cvmf ..\..\mainclass BTrek.jar com
move BTrek.jar ..\..\jarFile\
cd ..\..
echo "done creating the smart mrt BTrek jar file: BTrek.jar"

pause