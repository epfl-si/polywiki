# Workstation installation

The development is done in a VM, so you first need to install an Ubuntu 16.04 VM:

https://www.ubuntu.com/download/desktop

Then, inside the VM, launch these commands:

~~~
sudo apt install -y git
git clone https://github.com/epfl-idevelop/polywiki.git
sudo ./polywiki/install/workstation/install.sh
~~~

The application is now installed in **/opt/projects/polywiki**

## IntelliJ

The editor used is Intellij, you can download it here :

https://www.jetbrains.com/idea/download/#section=linux

## Gradle

In IntelliJ, configure your gradle home in :

~~~
File > Settings > Build, Execution, Deployment > Gradle
~~~

## Blackbox

blackbox_decrypt_all_files
