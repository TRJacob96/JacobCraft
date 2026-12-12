/*
 * Copyright (c) 2024 lax1dude, ayunami2000. All Rights Reserved.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED.
 * IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT,
 * INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT
 * NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
 * WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 * 
 */

package net.lax1dude.eaglercraft.v1_8.touch_gui;

import net.lax1dude.eaglercraft.v1_8.Touch;
import net.lax1dude.eaglercraft.v1_8.touch_gui.EnumTouchControl.TouchAction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

import java.util.*;

import com.carrotsearch.hppc.IntObjectHashMap;
import com.carrotsearch.hppc.IntObjectMap;
import com.carrotsearch.hppc.cursors.ObjectCursor;

public class TouchControls {

	public static final IntObjectMap<TouchControlInput> touchControls = new IntObjectHashMap<>();
	protected static Set<EnumTouchControl> touchControlPressed = EnumSet.noneOf(EnumTouchControl.class);

	protected static boolean isSneakToggled = false;

	public static void update(boolean screenTouched) {
		Minecraft mc = Minecraft.getMinecraft();
		int h = mc.displayHeight;
		final ScaledResolution sr = mc.scaledResolution;
		int fac = sr.getScaleFactor();
		if(screenTouched) {
			int touchPoints = Touch.touchPointCount();
			int[] loc;
			for(int i = 0; i < touchPoints; ++i) {
				int x = Touch.touchPointX(i);
				int y = h - Touch.touchPointY(i) - 1;
				int uid = Touch.touchPointUID(i);
				TouchControlInput input = touchControls.get(uid);
				if(input != null) {
					EnumTouchControl ctrl = input.control;
					loc = ctrl.getLocation(sr, TouchOverlayRenderer._fuck);
					loc[0] *= fac;
					loc[1] *= fac;
					int size = ctrl.getSize() * fac;
					if (x >= loc[0] && y >= loc[1] && x < loc[0] + size && y < loc[1] + size) {
						// Still inside the same control's hitbox. For a simple on/off
						// button that's all that matters, but a continuously-dragged
						// control (the joystick) needs its live position updated here
						// too - otherwise it's frozen at wherever the finger first
						// touched down, for as long as the finger stays within the
						// control's own bounding box (i.e. for the entire drag).
						int newX = x / fac;
						int newY = y / fac;
						if (input.x != newX || input.y != newY) {
							input.x = newX;
							input.y = newY;
							ctrl.invalid = true;
							mc.touchOverlayRenderer.invalidate();
						}
						continue;
					}
					EnumTouchControl[] en = EnumTouchControl._VALUES;
					for (int j = 0; j < en.length; ++j) {
						EnumTouchControl control = en[j];
						if(!control.visible) continue;
						loc = control.getLocation(sr, TouchOverlayRenderer._fuck);
						loc[0] *= fac;
						loc[1] *= fac;
						size = control.getSize() * fac;
						if (x >= loc[0] && y >= loc[1] && x < loc[0] + size && y < loc[1] + size) {
							touchControls.put(uid, new TouchControlInput(x / fac, y / fac, control));
							break;
						}
					}
				}
			}
			mc.ingameGUI.updateTouchEagler(mc.currentScreen == null);
		}else {
			// Every finger just left the screen at once (the common case: you
			// were only holding the joystick). The controls that were being
			// held are about to vanish from touchControls, which flips them
			// from "pressed, drawn at the last drag position" to "idle,
			// drawn centered" on the next render - but only if we actually
			// tell the renderer they're dirty. Without this, the overlay
			// framebuffer is never touched again and keeps showing whatever
			// was drawn at the moment of release forever (the joystick nub
			// frozen off-center, overhanging its base).
			if(!touchControls.isEmpty()) {
				for (ObjectCursor<TouchControlInput> input_ : touchControls.values()) {
					input_.value.control.invalid = true;
				}
				mc.touchOverlayRenderer.invalidate();
			}
			touchControls.clear();
			touchControlPressed.clear();
			mc.ingameGUI.updateTouchEagler(false);
		}
	}

	public static boolean handleTouchBegin(int uid, int pointX, int pointY) {
		Minecraft mc = Minecraft.getMinecraft();
		pointY = mc.displayHeight - pointY - 1;
		EnumTouchControl control = overlappingControl0(pointX, pointY, mc.scaledResolution);
		if(control != null) {
			int fac = mc.scaledResolution.getScaleFactor();
			touchControls.put(uid, new TouchControlInput(pointX / fac, pointY / fac, control));
			return true;
		}else {
			return mc.currentScreen == null && Minecraft.getMinecraft().ingameGUI.handleTouchBeginEagler(uid, pointX, pointY);
		}
	}

	public static boolean handleTouchEnd(int uid, int pointX, int pointY) {
		TouchControlInput removed = touchControls.remove(uid);
		if(removed != null) {
			// Same reasoning as the clear() case above, for when this finger
			// lifts while other fingers are still touching other controls
			// (so the screenTouched-false branch in update() never runs).
			removed.control.invalid = true;
			Minecraft.getMinecraft().touchOverlayRenderer.invalidate();
			return true;
		}else {
			Minecraft mc = Minecraft.getMinecraft();
			return mc.currentScreen == null && mc.ingameGUI.handleTouchEndEagler(uid, pointX, mc.displayHeight - pointY - 1);
		}
	}

	public static void resetSneak() {
		isSneakToggled = false;
	}

	public static void resetSneakInvalidate() {
		if(isSneakToggled) {
			isSneakToggled = false;
			EnumTouchControl.SNEAK.invalid = true;
			Minecraft.getMinecraft().touchOverlayRenderer.invalidate();
		}
	}

	public static void handleInput() {
		if(!touchControls.isEmpty()) {
			Set<EnumTouchControl> newPressed = EnumSet.noneOf(EnumTouchControl.class);
			TouchOverlayRenderer renderer = Minecraft.getMinecraft().touchOverlayRenderer;
			for (ObjectCursor<TouchControlInput> input_ : touchControls.values()) {
				TouchControlInput input = input_.value;
				TouchAction action = input.control.getAction();
				if(action != null) {
					action.call(input.control, input.x, input.y);
				}
				if(input.control.invalid) {
					renderer.invalidate();
				}
				newPressed.add(input.control);
			}
			touchControlPressed = newPressed;
		}else {
			touchControlPressed.clear();
		}
	}

	public static boolean isPressed(EnumTouchControl control) {
		return touchControlPressed.contains(control);
	}

	public static boolean getSneakToggled() {
		return isSneakToggled;
	}

	public static EnumTouchControl overlappingControl(int tx, int ty) {
		Minecraft mc = Minecraft.getMinecraft();
		ty = mc.displayHeight - ty - 1;
		return overlappingControl0(tx, ty, mc.scaledResolution);
	}

	/**+
	 * Returns the current analog movement vector from the on-screen joystick
	 * control, as {x, y} each normalized to roughly -1..1 (x: right positive,
	 * y: forward/up positive), or null if the joystick isn't currently held.
	 * Computed fresh from the live touch map every call, so there is no stale
	 * state to reset when the finger lifts.
	 */
	public static float[] getJoystickVector() {
		for (ObjectCursor<TouchControlInput> input_ : touchControls.values()) {
			TouchControlInput input = input_.value;
			if (input.control == EnumTouchControl.JOYSTICK) {
				Minecraft mc = Minecraft.getMinecraft();
				int[] pos = input.control.getLocation(mc.scaledResolution, TouchOverlayRenderer._fuck);
				int size = input.control.getSize();
				float cx = pos[0] + size / 2.0f;
				float cy = pos[1] + size / 2.0f;
				float baseR = size / 2.0f;
				float dx = input.x - cx;
				float dy = input.y - cy;
				float len = (float) Math.sqrt(dx * dx + dy * dy);
				if (len < 0.0001f) {
					return new float[] { 0.0f, 0.0f };
				}
				float clampedLen = Math.min(len, baseR);
				float nx = (dx / len) * (clampedLen / baseR);
				float ny = (dy / len) * (clampedLen / baseR);
				// screen-space y grows downward in this GUI's coordinate convention,
				// so flip it to make "up" (toward the top of the joystick) positive.
				return new float[] { nx, -ny };
			}
		}
		return null;
	}

	private static EnumTouchControl overlappingControl0(int pointX, int pointY, ScaledResolution sr) {
		EnumTouchControl[] en = EnumTouchControl._VALUES;
		int[] loc;
		int fac = sr.getScaleFactor();
		int size;
		for (int j = 0; j < en.length; ++j) {
			EnumTouchControl control = en[j];
			if(!control.visible) continue;
			loc = control.getLocation(sr, TouchOverlayRenderer._fuck);
			loc[0] *= fac;
			loc[1] *= fac;
			size = control.getSize() * fac;
			if (pointX >= loc[0] && pointY >= loc[1] && pointX < loc[0] + size && pointY < loc[1] + size) {
				return control;
			}
		}
		return null;
	}

}