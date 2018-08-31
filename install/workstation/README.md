# Workstation installation

The development is done in a VM, so you first need to install an Ubuntu 16.04 VM:

http://releases.ubuntu.com/16.04/ubuntu-16.04.5-desktop-amd64.iso

Next you need to import your GPG keys to be able to decrypt the files encrypted with [Blackbox](https://github.com/StackExchange/blackbox).
You can do this by copying your "~/.gnupg" directory through a shared folder:

https://help.ubuntu.com/community/VirtualBox/SharedFolders

**Important**: don't forget to install the **Guest Additions** in the VM because they are required for shared folders.

For example, if you have shared the directory "/opt/shared", launch this command on the host:

~~~
cp -r ~/.gnupg /opt/shared/gnupg
~~~
And this command on the VM:
~~~
sudo mkdir /opt/shared
sudo mount -t vboxsf -o uid=$UID,gid=$(id -g) shared /opt/shared
cp -r /opt/shared/gnupg ~/.gnupg
~~~

You will also need to import your SSH keys if you want to deploy the app to the test or production servers.

Finally inside the VM, launch these commands:

~~~
sudo apt install -y git
git clone https://github.com/epfl-idevelop/polywiki.git
sudo ./polywiki/install/workstation/install.sh
~~~

Then change the ownership of the **/opt** directory with your user, e.g.:
~~~
sudo chown -R myuser:myuser /opt
~~~

The application is now installed in **/opt/projects/polywiki**

And available at [https://wiki.eplf.ch](https://wiki.epfl.ch) (the /etc/hosts file is modified in the VM). Because it's
a self-signed certificate, you must add the security exception in your browser.

You can launch the IDE (Intellij IDEA) with:

~~~
/opt/apps/idea/current/bin/idea.sh &
~~~
