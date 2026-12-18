/*
 * This file is part of fabric-loom, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2023 FabricMC
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package net.fabricmc.loom.util.fmj;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jspecify.annotations.Nullable;

import dev.architectury.loom.metadata.JsonBackedExtendedModMetadata;
import dev.architectury.loom.metadata.ExtendedModMetadata;

public final class ModMetadataFabricModJson extends FabricModJson {
	private static final int FABRIC_SCHEMA_VERSION = -1;
	private final ExtendedModMetadata extendedModMetadata;
	private final FabricModJsonSource source;

	public ModMetadataFabricModJson(ExtendedModMetadata extendedModMetadata, FabricModJsonSource source) {
		super(getJsonForModMetadata(extendedModMetadata), source);
		this.extendedModMetadata = extendedModMetadata;
		this.source = source;
	}

	private static JsonObject getJsonForModMetadata(ExtendedModMetadata extendedModMetadata) {
		if (extendedModMetadata instanceof JsonBackedExtendedModMetadata jsonBacked) {
			return jsonBacked.getJson();
		}

		return new JsonObject();
	}

	public ExtendedModMetadata getModMetadata() {
		return extendedModMetadata;
	}

	@Override
	public String getId() {
		return Optional.ofNullable(extendedModMetadata.getId())
				.or(this::getIdFromSource)
				.orElseGet(super::getId);
	}

	private Optional<String> getIdFromSource() {
		if (source instanceof FabricModJsonSource.ZipSource zip) {
			return Optional.of(zip.zipPath().getFileName().toString());
		} else if (source instanceof FabricModJsonSource.DirectorySource directory) {
			return Optional.of(directory.directoryPath().toAbsolutePath().toString());
		} else if (source instanceof FabricModJsonSource.SourceSetSource sourceSets) {
			return Optional.ofNullable(sourceSets.fallbackModID());
		}

		return Optional.empty();
	}

	@Override
	public int getVersion() {
		// Technically not correct since we're not a real fabric.mod.json,
		// but this is needed for computing the hash code.
		return FABRIC_SCHEMA_VERSION;
	}

	@Override
	public @Nullable JsonElement getCustom(String key) {
		if (extendedModMetadata instanceof JsonBackedExtendedModMetadata jsonBacked) {
			return jsonBacked.getCustomValue(key);
		}

		return null;
	}

	@Override
	public List<String> getMixinConfigurations() {
		return extendedModMetadata.getMixinConfigs();
	}

	@Override
	public Map<String, ModEnvironment> getClassTweakers() {
		return extendedModMetadata.getAccessWideners()
				.stream()
				.collect(Collectors.toMap(Function.identity(), path -> ModEnvironment.UNIVERSAL));
	}
}
