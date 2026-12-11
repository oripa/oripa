/**
 * ORIPA - Origami Pattern Editor
 * Copyright (C) 2013-     ORIPA OSS Project  https://github.com/oripa/oripa
 * Copyright (C) 2005-2009 Jun Mitani         http://mitani.cs.tsukuba.ac.jp/

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package oripa.swing.view.file;

import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JFrame;

import oripa.gui.view.FrameView;
import oripa.gui.view.file.LoadingDirectoryChooserView;
import oripa.resource.ResourceHolder;
import oripa.resource.ResourceKey;
import oripa.resource.StringID;
import oripa.swing.view.util.Dialogs;

/**
 * @author OUCHI Koji
 *
 */
public class LoadingDirectoryChooser extends JFileChooser implements LoadingDirectoryChooserView {

    private static final long serialVersionUID = 1L;

    private final ResourceHolder resourceHolder;

    public LoadingDirectoryChooser(final String path, final ResourceHolder resourceHolder) {
        super(path);

        this.resourceHolder = resourceHolder;

        if (path != null) {
            File file = new File(path);
            this.setSelectedFile(file);
        }

        setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        setAcceptAllFileFilterUsed(true);

    }

    @Override
    public boolean showDialog(final FrameView parent) {
        return this.showOpenDialog((JFrame) parent) == JFileChooser.APPROVE_OPTION;
    }

    @Override
    public void showErrorMessage(final Exception e) {
        Dialogs.showErrorDialog(this,
                resourceHolder.getString(ResourceKey.ERROR, StringID.Error.LOAD_FAILED_ID), e);
    }
}
