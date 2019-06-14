# Workstation installation

The development is done in a VM, so you first need to install an Ubuntu 16.04 VM:

http://releases.ubuntu.com/16.04/ubuntu-16.04.5-desktop-amd64.iso

Next you need to import your GPG & SSH keys to be able to decrypt the files encrypted with [Blackbox](https://github.com/StackExchange/blackbox) and deploy the application.
You can do this by copying your "\~/.gnupg" and "\~/.ssh" directories through a shared folder (**important**: don't forget to install the **Guest Additions** in the VM because they are required for shared folders):

https://help.ubuntu.com/community/VirtualBox/SharedFolders

For example, if you have shared the directory "/opt/shared", launch these commands on the host:

~~~
cp -r ~/.gnupg /opt/shared
cp -r ~/.ssh /opt/shared
~~~
And these commands on the VM:
~~~
sudo mkdir /opt/shared
sudo mount -t vboxsf -o uid=$UID,gid=$(id -g) shared /opt/shared
cp -r /opt/shared/.gnupg ~/.gnupg
cp -r /opt/shared/.ssh ~/.ssh
~~~

Finally inside the VM, launch these commands:

~~~
sudo apt install -y git
git clone https://github.com/epfl-idevelop/polywiki.git
sudo ./polywiki/install/workstation/install.sh
sudo chown $USER:$USER /opt
~~~

The application is now installed in **/opt/projects/polywiki** and available at [https://wiki.epfl.ch](https://wiki.epfl.ch) (the /etc/hosts file is modified in the VM). Because it's
a self-signed certificate, you must add the security exception in your browser.

You can check your installation by launching the tests:

~~~
cd /opt/projects/polywiki
gradle test
~~~

#### Mac Os X

Black box and Gradle can be installed with `brew` (Tested on *10.12.6*):

~~~
brew install blackbox
brew install gradle
blackbox_decrypt_all_files
gradle war
~~~
