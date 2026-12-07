/*
 * Copyright (c) 2022 lax1dude. All Rights Reserved.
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

package net.lax1dude.eaglercraft.v1_8.internal.teavm;

import net.lax1dude.eaglercraft.v1_8.internal.IVertexArrayGL;
import net.lax1dude.eaglercraft.v1_8.internal.IBufferGL;
import net.lax1dude.eaglercraft.v1_8.internal.IProgramGL;
import net.lax1dude.eaglercraft.v1_8.internal.IShaderGL;
import net.lax1dude.eaglercraft.v1_8.internal.ITextureGL;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformAssets;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformInput;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime;
import net.lax1dude.eaglercraft.v1_8.internal.buffer.ByteBuffer;
import net.lax1dude.eaglercraft.v1_8.internal.buffer.FloatBuffer;
import net.lax1dude.eaglercraft.v1_8.internal.buffer.IntBuffer;
import net.lax1dude.eaglercraft.v1_8.opengl.EaglercraftGPU;
import net.lax1dude.eaglercraft.v1_8.opengl.ImageData;

import static net.lax1dude.eaglercraft.v1_8.internal.PlatformOpenGL.*;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.*;

import net.lax1dude.eaglercraft.v1_8.Base64;
import net.lax1dude.eaglercraft.v1_8.EagUtils;

public class EarlyLoadScreen {

	public static final String loadScreen = "iVBORw0KGgoAAAANSUhEUgAAAMAAAADACAYAAABS3GwHAAARJ0lEQVR4Xu2dCbRN9RfHNxmjDJGxKBrMswgZCmWWRCoZIpShR5KlyJxWRJQhlaGESjJFhjLzSivPnHmeh5Apzn99f2vdt+4993fuu/7hvdP+ftY6i3eG3++cc/d3//bev99dN5njOI4QopTkSp+bEAMFQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVUABENRQAUQ0FQFRDARDVpFD99EmcixcvysKFC2XFihWyfv162bt3r5w5c0YuX74st99+u2TMmFHy5csnDz30kJQvX14qVKhg9tn4/fffpUaNGmGHBg4cKG3atInfv2DBAnn++edvyJuJi4uT7Nmz35C2bha+FECPHj1k/PjxIe+kevXq8tVXX92s93RLOX78uIwYMUImTZok586ds/Z99uxZs+3bt09+/vlnGTNmjKRMmVKqVq1qjDpPnjwh10FANooUKRKye926dTfkWe++++4kb/zAlyHQxo0bwz6kggUL3pAPLrGZOnWqlCtXTj755BNP4/fiypUrxoP/888/YafAG7tJliyZFC5c+KYIoGjRoon9KqPClyPA5s2b/5MCePvtt2X06NFRfXBepEuXTu67776ww7YRAOelT58+5Nw//vjjX/UfACORH/CdADDkIw52U6BAAT+8b0969+7tafyIo1944QWpVq2a5M2b18T5CI0OHDggv/76q/z4448mDLp69aoUKlRIkicPHdgxImzatCmsb5uX3rp1a1Tv8csvv5TXX39dHMcJO//ll1+Wtm3bRtVOYuM7Adg+yFSpUkn+/PkT+13+38yePVs+/vhj6/VdunSRrl27Spo0aUKOZ8qUyWwIYVq0aCFHjx6Vjz76yOQBbv7880+5dOlSVAKIhq+//trT+F966SWTg/gFXwhg//79UqJECc93iqpIzpw5w47HxsYaj+kGwzxi5aVLlxoviqQTnixr1qxSsmRJeeaZZ6RmzZomRnaDEAWhSjDwyL/99pvceeedIftx37Vq1ZJDhw6F7G/cuLGMHDnSeGoYbufOna3PhkT4ueeei8qWkHT269fPeq5XWONOgKNh2rRp5n5tnh/Vo/fff9/63pIqvkiCV69efd3vD4JwGz/iYBj3E088IUOGDDHtIqS6cOGCKTni/zNnzpQXX3xR6tevL0eOHAnrt1WrVmHtnj59Oix8OXXqlDRp0iTM+OvWrWs8dSBMGTVqlPz1119h/XTo0CFq408IrwrQ9Saq3377rXTs2FGuXbsW1mXTpk1l6NChvjJ+4AsBrF27NqHPOAzUxINBzAqv/ssvv0TV1qpVq4ynPn/+fMj5CLcQr9tGBhg9gJjgDbdt2xZyGurwKFfedtttZj9ymS+++CKsrcyZM0v37t2jus9osFWAcufObfqJFjiGV1991Wr8cCrDhw8Pyz38gC8EAG997Ngxk+zZQIyL48FbcEyNsAWxdHB5EEYYExNjJogwwTRlyhQTAgWDahPCEDd16tSRRx55JGQ3avLw5khEMbGE8CuYxx57TD7//POQGB0h2N9//x3WPhJeVHNuBAhVNmzYENbU9YQ/s2bNknbt2plnc9OgQYP4cM6P+EIAAbZs2RL2jlEh8Zr9BCtXrpQ+ffqEXYdE7a233jKeMG3atCYs6t+/f9h5XpNrffv2DRvux40bZ7ykW6gQy+TJk83oEQwEYKNKlSrW/Ug+IdJIG2L0YHbu3GmdT4g2/JkzZ46p6NjmFuAIMF8RGNH8iK8EYKsARSp/IlbFrLHbc2HZAGJ5NzbDO3z4cFgcD5AsN2zYMKQJeHPEycEgecfoApG5sc1nACxvsGGbAHRTvHjxkF228AdEIwAIGaOZzfiR3I8dO1ZSpPBFHcUTXwnANgI8/PDDng+HSo/NyGzGD7zCjkBs76ZXr15hXj0Y1OThke+44w7rPZ44ccK63ys2tzmAYHD/7nJwtEsg3Pz000/SunVrM7vsBrkMRjtbydVv+EoA1zsCzJs3z/p5wKvZwgiEQzaw8MzGPffcIy1btvQ8htEgUniGvMGGLS8ACQkAXt09CWYbAbJkySI5cuTwtNXFixebuQWUl91gMg65jDuc8yu+EQC8Jer1biKNAF7e73qAl8uVK5f1EiTPSBBt4H5toUMwXuLwMnSMZoFEv3bt2mHdusMfYHsHkRLgJUuWSPPmza3GjxBx4sSJ/xnjB74RgM0oMFGFpcBe2ARzvUBgtqH+4MGDpgKCf728+KBBgyJ2Z5ukA8gZEmLNmjUJCgATcSdPngw7r1ixYtbmkZTD+G2zxhUrVjSrU1OnTp3QrfkK3wjAFv9jya9XeAJsx1D9cZdMI/2NcMANZm+ffvppM3EWCRiyV6ILUHmyMX36dJkxY4Zn0zt27LCK+98kwMuXLzflV8xhuEHRANUw93KM/wK+EQA+dDdeHjSAbYk0PuiEwNKFAQMGmOHeDTxqo0aNwu4HFSHMkgaDKpRt0iwA2kE87ga1+1deeUU6depkPD1yBYRTmHFGTP/ZZ5+FXYNlGO5VoNEmwJj0a9asmZkRd1OmTBnPKtZ/gWSObVFHEgRLA+AZg8FiMOxDtcVWjps/f77xam6wvgbJKwwGlRMY1vbt2816HlSOYHQwXrQdXBrFzC0M3Z1YwpNDLFihifKo+0ssWOOP5NEGEmVMMv1bKlWqJN99911IM5iNxvMEA6HgWQPrnCB2eHj3jPf/AxLjXbt2+SpH8E0R1+btUZ50hxGYuClbtqz5/LD0AWt6MI0fDEKTaOLs4FgZBoL1Lm7jx5dXAjO8ECQ89wcffBDSH0aBypUrWyeMMAogBMM5tjU20WJLgG0VICTAwYv8IPobYfwAjshv1SHfhEDw2Al9vxSTTe5Vo5ipRNnTXR5MCOQXMGiAuBghAtbeBwNjwhqj4Ni4ffv2kiFDhpDzkL9E+romRgCINFJFy4tSpUqZdTjutUOoQrlXoQJ3BSiaybVowejnN3wzAqBuv2jRIrM2B4kpSpDuagU8v7tig7+R+OJLGghFsAIUa4cCX6pBSIByJDaMMqilBzaAWjgqI1hSEQxmazHJ5V4CDeOHCAYPHhxyPv5G4uw12YaRZNmyZSZHwQwsvpu7Z88ec58YGZDQo697773XTHaVLl3afOsqW7ZsVpuLdgXojRRApCXrSRXf5ACE3Ax8EwIRcjOgAIhqKACiGgqAqIYCIKqhAIhqKACiGgqAqIYCIKqhAIhqKACiGgqAqIYCIKqhAIhqKACiGgqAqIYCIKqhAIhqKACiGgqAqIYCIKqhAIhqKACiGgqAqIYCIKqhAIhqKACiGgqAqIYCIKqhAIhqKACiGgqAqIYCIKqhAIhqKACiGgqAqIYCIKqhAIhqKIAbAH4dfvbs2TegJXKrSVIC6Nq1q1SqVClsc/9Cuw38EPa8efNu+vuz9TNmzBipU6fOTe97woQJ5t3gh7RvFbfqvSYWSe6X4hs3biydOnVKrPeRZMGvxWOUgdBmzpwpTz75ZJK9Vz+RpH4pHiNAnjx5rAI4fvy4tGrVSl577TWpUaOGeceDBw+WgwcPSqZMmWTx4sXx771gwYLGK4OWLVtK+fLlJS4uTrZu3SpvvvmmzJ8/X1atWiXJkiWTbNmyGaNq3ry5+RucP39ePv30U1m+fLmcO3dOqlWrJh07djT9LVq0KKwfhEB169aNHwXQZ4UKFUyfW7Zskbvuuku6dOkiZcuWNdceO3ZMhgwZIuvXr5esWbNKw4YN5cMPPzQGniFDBqv9rF69WsaNGyejR482TmLo0KFy//33x5/7zTffyNSpU+X06dPy4IMPSufOnc2/INKxCxcuyNixY2XZsmXmWYsWLSoxMTGSPXt26dOnj/V5I7XnO5wkRExMjDN8+HDPO4qNjXVq1Kjh7N6925k3b55Tr14958SJE+b81q1bO3Pnzg27tkWLFua8uLg45+rVqyHH8fe2bducpk2bOgsWLIg/1qNHD6dDhw7Orl27nLNnzzozZ850VqxY4dlP27ZtnVmzZsVfjz4bNWrkbNq0yblw4YIzYcIEp27dus61a9fMOe3bt3d69+7tnDp1yjlw4IDTpk0bp2LFis7p06c9nx33NH/+fHMc7Q0bNiz+3L179zpVqlRx1q9f71y6dMnZsGGDM2rUKHM80jHQs2dPp1u3bs7Bgwedc+fOOSNHjnRatmwZ/67c7zWh9vxGkguBpk+fbrZgAp6xdOnS0qRJE+nRo4ecPHlSBg0aJJkzZ07Q6TRq1EgKFy4cdl7y5MnlgQceMMdXrFgh1atXlyNHjhjPP2XKFMmdO7e5pl69egn24QZeukCBAmY3PDy8N0axS5cumZEh8EwZM2aUdu3aGY/tBa7btm2b9OvXz5xSv359adGihbRv315Sp04tKVKkMFu6dOkkVapUUqhQIbOBSMcwEi1dulRmzJghWbJkMeejzVq1asnu3btDRpgAkdrzI0lOAAnlAA0aNJDJkyebMKdkyZJRvXOEOcEsWbJEJk2aJPv27ZOLFy+aQ0WKFDH/Hj582AgjV65cUbXtBcKyADBSAOOHMadNmzYk1MmZM2fEviCWo0ePStWqVUPOQ9j31FNPSY4cOUy4MmrUKDlz5ozky5fPvMf8+fNHPIbwMSBQN4cOHbIKIFJffiTJCSASSAQHDBggjz76qGzYsEHmzJkjtWvXNpfAaL0IxPYAIweMpX///lKqVCljjBhxArE9Yl/0c+DAgfgRIJhI/UQDPC3ibhhqIN4PGKKNQPILwebNmzf+FFTGxo8fbwQAkHNgw/kLFy40udL3338vadKk8TyGZ8Xz/PDDD565h+15I/XlN5JUGTQhJk6caEKUXr16Se/evWXEiBGyc+dOcxkSze3bt8vVq1cjNnP58mXkPSZcSJkypWzcuFGmTZsWfw1GCwgMCe+ePXtMQjxr1ixZuXLldfXjBcIqhGPDhg0zCSuMH4mtF2vWrDGHgo0fFCtWTHbs2GGePzY21iSy+/fvN8+PDaMNnjPSMTwrjHngwIHxo+HmzZulZ8+ecuXKFevzRmoPvPfeeybhD5DQ34lNkhMAvLF7LgD1/XXr1pm4HHEwvFqJEiWkWbNm8s4775gwBv+HsTz++OOmKuMFvB7i3HfffVdq1qwpI0eOlMqVK4ecjjZRYUE15NlnnzXVo0C4FW0/kUDfqLggn+nevXt8aIP42g28c7ly5cL2Q7wYwVASLV68uKRPn17eeOMNMyJA0H379jWjW6RjAM4Elbdu3bqZShaqUcgB0D5wP29C7fmNJFUG1QpKshD23Llztb6CRMNXOcB/BeQb8PZlypSJD4EwcpFbD0eARAAJMHKAtWvXmnAOIRhKoYFqEbl1UABENUkuCSbkVkIBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVEMBENVQAEQ1FABRDQVAVPM/7MRdVzb/GBYAAAAASUVORK5CYII=";
	public static final String enableScreen = "iVBORw0KGgoAAAANSUhEUgAAAIAAAACACAYAAADDPmHLAAAACXBIWXMAAC4jAAAuIwF4pT92AAAEAklEQVR42u2dvXbjIBBG7T0+xw+gTp06v//LmE6dO/VR5a3wGZNh+BGSFeveJgkIBrDy8TGKds8/Pz/PExyW8/P55AY4MP9YgmNzmeeZVUABAA8AKADgAQAFADwAoACABwAUAPAAgAIAHgBQAMADAAoAeABAAY7LOI7fpQDX65VPtZCt18w5d7rdbigAbOgBxnE8DcPwJnnDMCTrNJlsUVcizTnj9HWxeVvINfN9y361OdTEk30551ZZt3PsvYDYxOSChoPQ6sJ21mRLBm61jY0lpy61gDKWNdfcNcv5wErWLbfPF88I9/s9WtayzopXS85YtPqcMeT23SqedV1pucal1V4iTUooV/IaWSfbWHU5JmkvpmzrsayaB9DqfJnVTpMff72sc869/WzVlcjjOI7mOOVYfBzfT05exLfT5pqae008a71Ly6tPASV79CfPylvFjpm+teLH+tXiF5nA2LOAUMpCibckWpPBUOJT20btFuDjyK8p+S45Z4fX+ti+LDb3pef62PosWbfkDbBW8mFPhB/gt8Vr7gG+kZK9+C/GM2+ArffnnKRHbT5gSdJoK0+ydrziGyCW115LolLxnHOr59q3lt89b6U8Czg4pgdI5bUtKY3VzfOclGBtTLVSmmqn1cdyC7Iud+5791KX1MLJDz3Mg2s59pK6sM/asdTmLrRx5pzjS+e+awWw9lstVeuv1/a10rqwT8sn5LQr8RzaMVfmKrR2qfnFjs57/puLS0nyoTZp0fL8XGq+ap8v4AES+3Msx74kN2/tmblewWoXPl9o+RykZH5/5hTQYv+y+vj084XcPHpJbHmt1s7yGbV1q+UBnHO/gnoZje2RmuzK/Vr2F3sWEF6TGkvutqH5CG08qTmk5u77tLyK5Qtq62rgxRA8AO8FHBkygQeHLQAFADwAoACABwAUAPAAgAIAHgBQAMADAAoAeABAAQAPACgA4AEABQA8AKAAgAcAFAC+3gNM03Tqum7VQSyN4dtvMdZDKcBWC9oqhr8JoIEHeDwep77vf5VJfL0vl9fLa/u+f+vPfx9eszSGNXZo5AH6vlcXW36gsqykrzViwAIPYL3r3nXd63v5m6i9J2+VaT8viWGNHZQbYE97+KdjHPIGKH0XPSyL7eXSjPk2YZlsN03Tq21OjLAs598ZggIT2MpMbW3IMICFN0Dsv4xpfUbfAvIAK9wAcOAtAMgDwJHzAIACAB4AUADAAwAKAHgAQAEADwAoAOABAAUAPACgAIAHABQA8ACAAgAeAFAAwAMACgB4AEABAA8AKADgAQAFADwAoACABwAUAPAAgAIAHgBQAMADAAoAeABAAQAPACgA4AEABQA8AKAAgAcAFADwANCe/0of1jQ8XY5YAAAAAElFTkSuQmCC";
	public static final String pressDeleteText = "iVBORw0KGgoAAAANSUhEUgAAAYAAAAAQCAYAAAAf1qhIAAAAxHpUWHRSYXcgcHJvZmlsZSB0eXBlIGV4aWYAAHjabVBbDsMgDPvnFDtCXoVwHLp20m6w489AkNZtlnDcJDUh6Xw9H+nWIWzJtuK55kyAVavSIJwm2mAmGzzgS/E1nyISCVKKqPFDnpFXfjVG5Aa1fRj5PQr7tVAt/P3LKC7SPpFAHGFUw0hlFjgM2nwW5erl8wn7SVf4PKnTHq5jIvr9toLtHRvuUZFTWQmsmucA2o8lbRAFjERvREPP+GCOSbCQf3taSG9BflnMtBtpAwAAAAlwSFlzAAAOxAAADsQBlSsOGwAAAilJREFUeNrtXFsSgyAMrI735GyetP1yhnEoCWQDUXb/HApsXiQg9vMhCIIglsSWUvqWGs7z3J4gQIl/zv2ffNfv7u0WuVNK38h6i85vBf6z4mvE3D32GamT2f4T0X/3nNB5ntv1XFs4I+HOv+ZUuXy1/qhEFD1RPnXxfCpmBv+IxTWyTmb7j2b+lNJ3NM/9bVsaTQJ7chVJEASBwrGq4EwCBEGsviaJCeCqpO/n5dI5O7IdvRVDjn3nnusLJV+tv2QfKz+N/S38tfP/49/yjOJf4i6Nb9nae8ePp3165UStHwh+3vFXkx0Rn7X+GyqopKDobW8xkMRXUjDiHYBm7Jb5NP2lZys/zfi9/LVctfx75LHa2RovI/TXolekfazxO5ufd/xZ7WPV36HNQsjqXOrvVf2Xbv0Q47eqKx2/IYqLaPrj8el74vdAGbZ2nbT0dvuaS2qn89qPEGaOr7Vv5MQ8k9so/bEweu9iX/OfAzmRtu0ilCeBWjvhn7g8x9fYN6qtpePEGbb30B9jbZ21I/effVWlSIHMioggiLfDJQHkWw7p4wb0xw8tL1u8Fn/vDzqs44+0Sc9Yo30meqGC1p+3/qPbZza/kfNLc22tZ4ulhXXmNVD0X0FYtsW919hQMkq3XHr4Id7NoOyv4V+6+YDUf2187S20ET7eEsfe9vGWLzo/zfwI+7T4H4/8iGWw0o6BoH9NPwIiCIIg4oPbAOL11Rm3vgT9q4wf9EvmXAdD8AMAAAAASUVORK5CYII=";

	private static IBufferGL vbo = null;
	private static IProgramGL program = null;

	private static ITextureGL pressDeleteTexture = null;
	private static IProgramGL pressDeleteProgram = null;

	private static ITextureGL finalTexture = null;

	public static void paintScreen(int glesVers, boolean vaos, boolean showPressDeleteText) {
		boolean gles3 = glesVers >= 300;
		
		// create textures:
		
		ITextureGL tex = _wglGenTextures();
		_wglActiveTexture(GL_TEXTURE0);
		_wglBindTexture(GL_TEXTURE_2D, tex);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
		
		ImageData img = PlatformAssets.loadImageFile(Base64.decodeBase64(loadScreen));
		ByteBuffer upload = PlatformRuntime.allocateByteBuffer(192*192*4);
		IntBuffer pixelUpload = upload.asIntBuffer();
		pixelUpload.put(img.pixels);
		pixelUpload.flip();
		_wglTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, 192, 192, 0, GL_RGBA, GL_UNSIGNED_BYTE, pixelUpload);
		
		pressDeleteTexture = _wglGenTextures();
		_wglBindTexture(GL_TEXTURE_2D, pressDeleteTexture);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
		
		pixelUpload.clear();
		img = PlatformAssets.loadImageFile(Base64.decodeBase64(pressDeleteText));
		pixelUpload.put(img.pixels);
		pixelUpload.flip();
		_wglTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, 384, 16, 0, GL_RGBA, GL_UNSIGNED_BYTE, pixelUpload);
		
		// create vertex buffer:
		
		FloatBuffer vertexUpload = upload.asFloatBuffer();
		vertexUpload.clear();
		vertexUpload.put(0.0f); vertexUpload.put(0.0f);
		vertexUpload.put(0.0f); vertexUpload.put(1.0f);
		vertexUpload.put(1.0f); vertexUpload.put(0.0f);
		vertexUpload.put(1.0f); vertexUpload.put(0.0f);
		vertexUpload.put(0.0f); vertexUpload.put(1.0f);
		vertexUpload.put(1.0f); vertexUpload.put(1.0f);
		vertexUpload.flip();
			
		vbo = _wglGenBuffers();
		_wglBindBuffer(GL_ARRAY_BUFFER, vbo);
		_wglBufferData(GL_ARRAY_BUFFER, vertexUpload, GL_STATIC_DRAW);
		
		PlatformRuntime.freeByteBuffer(upload);

		// compile the splash shader:
		
		IShaderGL vert = _wglCreateShader(GL_VERTEX_SHADER);
		_wglShaderSource(vert, gles3
				? "#version 300 es\nprecision mediump float; layout(location = 0) in vec2 a_pos; out vec2 v_pos; void main() { gl_Position = vec4(((v_pos = a_pos) - 0.5) * vec2(2.0, -2.0), 0.0, 1.0); }"
				: "#version 100\nprecision mediump float; attribute vec2 a_pos; varying vec2 v_pos; void main() { gl_Position = vec4(((v_pos = a_pos) - 0.5) * vec2(2.0, -2.0), 0.0, 1.0); }");
		_wglCompileShader(vert);
		
		IShaderGL frag = _wglCreateShader(GL_FRAGMENT_SHADER);
		_wglShaderSource(frag, gles3
				? "#version 300 es\nprecision mediump float; precision mediump sampler2D; in vec2 v_pos; layout(location = 0) out vec4 fragColor; uniform sampler2D tex; uniform vec2 aspect; void main() { fragColor = vec4(textureLod(tex, clamp(v_pos * aspect - ((aspect - 1.0) * 0.5), 0.02, 0.98), 0.0).rgb, 1.0); }"
				: "#version 100\nprecision mediump float; precision mediump sampler2D; varying vec2 v_pos; uniform sampler2D tex; uniform vec2 aspect; void main() { gl_FragColor = vec4(texture2D(tex, clamp(v_pos * aspect - ((aspect - 1.0) * 0.5), 0.02, 0.98)).rgb, 1.0); }");
		_wglCompileShader(frag);
		
		program = _wglCreateProgram();
		
		_wglAttachShader(program, vert);
		_wglAttachShader(program, frag);
		if(!gles3) {
			_wglBindAttribLocation(program, 0, "a_pos");
		}
		_wglLinkProgram(program);
		_wglDetachShader(program, vert);
		_wglDetachShader(program, frag);
		_wglDeleteShader(vert);
		_wglDeleteShader(frag);
		
		_wglUseProgram(program);
		_wglUniform1i(_wglGetUniformLocation(program, "tex"), 0);

		// compile the delete key text shader:
		
		if(showPressDeleteText) {
			vert = _wglCreateShader(GL_VERTEX_SHADER);
			_wglShaderSource(vert, gles3
					? "#version 300 es\nprecision mediump float; layout(location = 0) in vec2 a_pos; out vec2 v_pos; uniform vec4 u_textBounds; void main() { v_pos = a_pos; gl_Position = vec4(u_textBounds.xy + u_textBounds.zw * a_pos, 0.0, 1.0); }"
					: "#version 100\nprecision mediump float; attribute vec2 a_pos; varying vec2 v_pos; uniform vec4 u_textBounds; void main() { v_pos = a_pos; gl_Position = vec4(u_textBounds.xy + u_textBounds.zw * a_pos, 0.0, 1.0); }");
			_wglCompileShader(vert);
			
			frag = _wglCreateShader(GL_FRAGMENT_SHADER);
			_wglShaderSource(frag, gles3
					? "#version 300 es\nprecision mediump float; precision mediump sampler2D; in vec2 v_pos; layout(location = 0) out vec4 fragColor; uniform sampler2D tex; void main() { fragColor = textureLod(tex, v_pos, 0.0); if(fragColor.a < 0.01) discard; }"
					: "#version 100\nprecision mediump float; precision mediump sampler2D; varying vec2 v_pos; uniform sampler2D tex; void main() { gl_FragColor = texture2D(tex, v_pos); if(gl_FragColor.a < 0.01) discard; }");
			_wglCompileShader(frag);
			
			pressDeleteProgram = _wglCreateProgram();
			
			_wglAttachShader(pressDeleteProgram, vert);
			_wglAttachShader(pressDeleteProgram, frag);
			if(!gles3) {
				_wglBindAttribLocation(pressDeleteProgram, 0, "a_pos");
			}
			_wglLinkProgram(pressDeleteProgram);
			_wglDetachShader(pressDeleteProgram, vert);
			_wglDetachShader(pressDeleteProgram, frag);
			_wglDeleteShader(vert);
			_wglDeleteShader(frag);
			
			_wglUseProgram(pressDeleteProgram);
			_wglUniform1i(_wglGetUniformLocation(pressDeleteProgram, "tex"), 0);
		}

		int width = PlatformInput.getWindowWidth();
		int height = PlatformInput.getWindowHeight();
		float x, y;
		if(width > height) {
			x = (float)width / (float)height;
			y = 1.0f;
		}else {
			x = 1.0f;
			y = (float)height / (float)width;
		}
		
		_wglActiveTexture(GL_TEXTURE0);
		_wglBindTexture(GL_TEXTURE_2D, tex);
		
		_wglViewport(0, 0, width, height);
		_wglClearColor(1.0f, 1.0f, 1.0f, 1.0f);
		_wglClear(GL_COLOR_BUFFER_BIT);

		_wglUseProgram(program);
		_wglUniform2f(_wglGetUniformLocation(program, "aspect"), x, y);
		
		IVertexArrayGL vao = null;
		if(vaos) {
			vao = _wglGenVertexArrays();
			_wglBindVertexArray(vao);
		}
		_wglEnableVertexAttribArray(0);
		_wglVertexAttribPointer(0, 2, GL_FLOAT, false, 8, 0);
		_wglDrawArrays(GL_TRIANGLES, 0, 6);

		if(showPressDeleteText) {
			renderPressDeleteText(x, y);
		}
		
		_wglDisableVertexAttribArray(0);
		
		PlatformInput.update();
		EagUtils.sleep(50); // allow webgl to flush

		_wglUseProgram(null);
		_wglBindBuffer(GL_ARRAY_BUFFER, null);
		_wglBindTexture(GL_TEXTURE_2D, null);
		_wglDeleteTextures(tex);
		if(vaos) {
			_wglDeleteVertexArrays(vao);
		}
	}

	public static void paintEnable(boolean vaos, boolean showPressDeleteText) {
		
		ITextureGL tex = _wglGenTextures();
		_wglActiveTexture(GL_TEXTURE0);
		_wglBindTexture(GL_TEXTURE_2D, tex);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
		ImageData img = PlatformAssets.loadImageFile(Base64.decodeBase64(enableScreen));
		IntBuffer upload = PlatformRuntime.allocateIntBuffer(128*128);
		upload.put(img.pixels);
		upload.flip();
		_wglTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, 128, 128, 0, GL_RGBA, GL_UNSIGNED_BYTE, upload);
		
		PlatformRuntime.freeIntBuffer(upload);
		
		_wglUseProgram(program);

		int width = PlatformInput.getWindowWidth();
		int height = PlatformInput.getWindowHeight();
		float x, y;
		if(width > height) {
			x = (float)width / (float)height;
			y = 1.0f;
		}else {
			x = 1.0f;
			y = (float)height / (float)width;
		}
		
		_wglActiveTexture(GL_TEXTURE0);
		_wglBindTexture(GL_TEXTURE_2D, tex);
		
		_wglViewport(0, 0, width, height);
		_wglClearColor(1.0f, 1.0f, 1.0f, 1.0f);
		_wglClear(GL_COLOR_BUFFER_BIT);
		
		_wglUniform2f(_wglGetUniformLocation(program, "aspect"), x, y);

		IVertexArrayGL vao = null;
		if(vaos) {
			vao = _wglGenVertexArrays();
			_wglBindVertexArray(vao);
		}
		_wglBindBuffer(GL_ARRAY_BUFFER, vbo);
		_wglEnableVertexAttribArray(0);
		_wglVertexAttribPointer(0, 2, GL_FLOAT, false, 8, 0);
		_wglDrawArrays(GL_TRIANGLES, 0, 6);
		
		if(showPressDeleteText) {
			renderPressDeleteText(x, y);
		}
		
		_wglDisableVertexAttribArray(0);
		
		PlatformInput.update();
		EagUtils.sleep(50); // allow webgl to flush

		_wglUseProgram(null);
		_wglBindBuffer(GL_ARRAY_BUFFER, null);
		_wglBindTexture(GL_TEXTURE_2D, null);
		_wglDeleteTextures(tex);
		if(vaos) {
			_wglDeleteVertexArrays(vao);
		}
		
	}

	public static void loadFinal(byte[] image) {
		ImageData img = PlatformAssets.loadImageFile(image);
		if(img == null) {
			return;
		}
		finalTexture = _wglGenTextures();
		_wglActiveTexture(GL_TEXTURE0);
		_wglBindTexture(GL_TEXTURE_2D, finalTexture);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
		_wglTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
		IntBuffer upload = PlatformRuntime.allocateIntBuffer(img.width * img.height);
		upload.put(img.pixels);
		upload.flip();
		_wglTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, img.width, img.height, 0, GL_RGBA, GL_UNSIGNED_BYTE, upload);
		PlatformRuntime.freeIntBuffer(upload);
	}

	public static void paintFinal(boolean vaos, boolean softVAOs, boolean showPressDeleteText) {
		if(finalTexture == null) return;
		
		_wglBindTexture(GL_TEXTURE_2D, finalTexture);
		_wglUseProgram(program);

		int width = PlatformInput.getWindowWidth();
		int height = PlatformInput.getWindowHeight();
		float x, y;
		if(width > height) {
			x = (float)width / (float)height;
			y = 1.0f;
		}else {
			x = 1.0f;
			y = (float)height / (float)width;
		}
		
		_wglActiveTexture(GL_TEXTURE0);
		_wglBindTexture(GL_TEXTURE_2D, finalTexture);
		
		_wglViewport(0, 0, width, height);
		_wglClearColor(1.0f, 1.0f, 1.0f, 1.0f);
		_wglClear(GL_COLOR_BUFFER_BIT);
		
		_wglUniform2f(_wglGetUniformLocation(program, "aspect"), x, y);

		IVertexArrayGL vao = null;
		if(vaos) {
			if(softVAOs) {
				vao = EaglercraftGPU.createGLVertexArray();
				EaglercraftGPU.bindGLVertexArray(vao);
			}else {
				vao = _wglGenVertexArrays();
				_wglBindVertexArray(vao);
			}
		}
		if(vaos && softVAOs) {
			EaglercraftGPU.bindVAOGLArrayBuffer(vbo);
			EaglercraftGPU.enableVertexAttribArray(0);
			EaglercraftGPU.vertexAttribPointer(0, 2, GL_FLOAT, false, 8, 0);
			EaglercraftGPU.drawArrays(GL_TRIANGLES, 0, 6);
		}else {
			_wglBindBuffer(GL_ARRAY_BUFFER, vbo);
			_wglEnableVertexAttribArray(0);
			_wglVertexAttribPointer(0, 2, GL_FLOAT, false, 8, 0);
			_wglDrawArrays(GL_TRIANGLES, 0, 6);
		}
		
		if(!softVAOs && showPressDeleteText) {
			renderPressDeleteText(x, y);
		}

		if(!softVAOs) {
			_wglDisableVertexAttribArray(0);
		}
		
		PlatformInput.update();
		EagUtils.sleep(50); // allow webgl to flush

		_wglUseProgram(null);
		if(!(vaos && softVAOs)) {
			_wglBindBuffer(GL_ARRAY_BUFFER, null);
		}
		_wglBindTexture(GL_TEXTURE_2D, null);
		if(softVAOs) {
			EaglercraftGPU.clearCurrentBinding(EaglercraftGPU.CLEAR_BINDING_ACTIVE_TEXTURE | EaglercraftGPU.CLEAR_BINDING_TEXTURE0);
		}
		if(vaos) {
			if(softVAOs) {
				EaglercraftGPU.destroyGLVertexArray(vao);
			}else {
				_wglDeleteVertexArrays(vao);
			}
		}
	}

	private static void renderPressDeleteText(float aspectX, float aspectY) {
		aspectX = 1.0f / aspectX;
		aspectY = 1.0f / aspectY;
		float deleteTextRatio = 16.0f / 384.0f;
		float originX = -aspectX;
		float originY = -aspectY + deleteTextRatio * 3.0f * aspectY;
		float width = aspectX * 2.0f;
		float height = aspectY * deleteTextRatio * 2.0f;
		_wglUseProgram(pressDeleteProgram);
		_wglUniform4f(_wglGetUniformLocation(pressDeleteProgram, "u_textBounds"), originX, originY, width, -height);
		_wglBindTexture(GL_TEXTURE_2D, pressDeleteTexture);
		_wglDrawArrays(GL_TRIANGLES, 0, 6);
	}

	public static void destroy() {
		if(vbo != null) {
			_wglDeleteBuffers(vbo);
			vbo = null;
		}
		if(program != null) {
			_wglDeleteProgram(program);
			program = null;
		}
		if(pressDeleteTexture != null) {
			_wglDeleteTextures(pressDeleteTexture);
			pressDeleteTexture = null;
		}
		if(pressDeleteProgram != null) {
			_wglDeleteProgram(pressDeleteProgram);
			pressDeleteProgram = null;
		}
		if(finalTexture != null) {
			_wglDeleteTextures(finalTexture);
			finalTexture = null;
		}
	}

}