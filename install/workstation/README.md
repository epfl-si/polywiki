# Workstation installation

The development is done in a VM, so you first need to install an Ubuntu 16.04 VM:

https://www.ubuntu.com/download/desktop

Next you need to import your GPG keys to be able to decrypt the files encrypted with [Blackbox](https://github.com/StackExchange/blackbox).

You can do this by copying your "~/.gnupg" directory through a shared folder:

https://help.ubuntu.com/community/VirtualBox/SharedFolders

Finally inside the VM, launch these commands:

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
