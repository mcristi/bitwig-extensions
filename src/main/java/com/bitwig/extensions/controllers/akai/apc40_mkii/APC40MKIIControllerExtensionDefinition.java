package com.bitwig.extensions.controllers.akai.apc40_mkii;

import java.util.UUID;

import com.bitwig.extension.api.PlatformType;
import com.bitwig.extension.controller.AutoDetectionMidiPortNamesList;
import com.bitwig.extension.controller.ControllerExtension;
import com.bitwig.extension.controller.ControllerExtensionDefinition;
import com.bitwig.extension.controller.ControllerIcon;
import com.bitwig.extension.controller.api.ControllerHost;

public class APC40MKIIControllerExtensionDefinition extends ControllerExtensionDefinition
{
   private final static UUID ID = UUID.fromString("ae1ed4e5-935d-4f6f-bb9c-f3312e73ed28");

   @Override
   public String getName()
   {
      return "APC40 mkII";
   }

   @Override
   public String getVersion()
   {
      return "1.2";
   }

   @Override
   public String getAuthor()
   {
      return "mcristi";
   }

   @Override
   public UUID getId()
   {
      return ID;
   }

   @Override
   public int getRequiredAPIVersion()
   {
      return 26;
   }

   @Override
   public ControllerIcon getIcon()
   {
      return ControllerIcon.PADS;
   }

   @Override
   public String getHardwareVendor()
   {
      return "Akai";
   }

   @Override
   public String getHardwareModel()
   {
      return getName();
   }

   @Override
   public String getHelpFilePath()
   {
      return "Controllers/Akai/APC40 MKII.pdf";
   }

   @Override
   public int getNumMidiInPorts()
   {
      return 1;
   }

   @Override
   public int getNumMidiOutPorts()
   {
      return 1;
   }

   @Override
   public ControllerExtension createInstance(final ControllerHost host)
   {
      return new MeliAPC40MKIIControllerExtension(this, host);
   }

   @Override
   public void listAutoDetectionMidiPortNames(
      final AutoDetectionMidiPortNamesList list,
      final PlatformType platformType)
   {
      final String[] inputNames = new String[1];
      final String[] outputNames = new String[1];

      switch (platformType)
      {
         case LINUX ->
         {
            inputNames[0] = "APC40 mkII MIDI 1";
            outputNames[0] = "APC40 mkII MIDI 1";
         }
         case WINDOWS, MAC ->
         {
            inputNames[0] = "APC40 mkII";
            outputNames[0] = "APC40 mkII";
         }
      }

      list.add(inputNames, outputNames);
   }

   public static APC40MKIIControllerExtensionDefinition getInstance()
   {
      return mInstance;
   }

   private static final APC40MKIIControllerExtensionDefinition mInstance = new APC40MKIIControllerExtensionDefinition();
}
